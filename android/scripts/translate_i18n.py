import json, os, time, sys
import translators as ts

ROOT = os.path.dirname(os.path.dirname(__file__))
I18N = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'i18n')
EN = json.load(open(os.path.join(I18N, 'en.json'), encoding='utf-8'))
CODES = ['af','am','ar','az','be','bg','bn','bs','ca','cs','da','de','el','es','et','eu','fa','fi','fil','fr','ga','gl','gu','ha','he','hi','hr','hu','hy','id','is','it','ja','ka','kk','km','kn','ko','ky','lo','lt','lv','mk','ml','mn','mr','ms','my','nb','ne','nl','or','pa','pl','pt','pt-BR','ro','ru','si','sk','sl','sq','sr','sv','sw','ta','te','th','tl','uk','ur','uz','vi','zh-CN','zh-TW','zu','as','cy','eo','fy','gd','ht','ig','jw','ku','lb','mg','mi','mt','no','ny','ps','sd','sm','sn','so','st','su','tg','tk','tt','ug','xh','yi','yo']
SKIP = {'languageCode'}

# translators package lang code mapping
TLANG = {'fil':'tl','jw':'jw','nb':'no','pt-BR':'pt','zh-CN':'zh-Hans','zh-TW':'zh-Hant','he':'he','sr':'sr','tl':'tl'}

def t_one(text, target):
    for engine in ('bing', 'google', 'yandex'):
        try:
            r = ts.translate_text(text, to_language=target, translator=engine)
            if isinstance(r, str) and r.strip():
                return r
        except Exception:
            time.sleep(1)
    return text

def translate_lang(code):
    path = os.path.join(I18N, f'{code.lower()}.json')
    if os.path.exists(path):
        existing = json.load(open(path, encoding='utf-8'))
        sample_keys = ['tabTunnel','actionConnect','statusConnected','settingsTitle','sectionAppearance']
        if any(existing.get(k) != EN.get(k) for k in sample_keys if k in EN):
            print(code, 'skip', flush=True)
            return True
    target = TLANG.get(code, code.split('-')[0])
    keys = list(EN.keys())
    out = dict(EN)
    for i, k in enumerate(keys):
        v = EN[k]
        if k in SKIP or not v.strip():
            out[k] = v
            continue
        out[k] = t_one(v, target)
        if i % 20 == 0:
            print(code, i, '/', len(keys), flush=True)
            time.sleep(0.5)
        else:
            time.sleep(0.15)
    out['languageCode'] = code.lower()
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(out, f, ensure_ascii=False, indent=2)
    print(code, 'ok', flush=True)
    return True

if __name__ == '__main__':
    langs = sys.argv[1:] or CODES
    for c in langs:
        try:
            translate_lang(c)
        except Exception as e:
            print(c, 'fail', e, flush=True)
