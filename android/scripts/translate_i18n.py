import json, os, re, sys, time
from multiprocessing import Pool
import translators as ts

ROOT = os.path.dirname(os.path.dirname(__file__))
I18N = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'i18n')
EN = json.load(open(os.path.join(I18N, 'en.json'), encoding='utf-8'))
CODES = ['af','am','ar','az','be','bg','bn','bs','ca','cs','da','de','el','es','et','eu','fa','fi','fil','fr','ga','gl','gu','ha','he','hi','hr','hu','hy','id','is','it','ja','ka','kk','km','kn','ko','ky','lo','lt','lv','mk','ml','mn','mr','ms','my','nb','ne','nl','or','pa','pl','pt','pt-BR','ro','ru','si','sk','sl','sq','sr','sv','sw','ta','te','th','tl','uk','ur','uz','vi','zh-CN','zh-TW','zu','as','cy','eo','fy','gd','ht','ig','jw','ku','lb','mg','mi','mt','no','ny','ps','sd','sm','sn','so','st','su','tg','tk','tt','ug','xh','yi','yo']
SKIP = {'languageCode'}
SEP = "\n<<<№9>>>\n"
ENGINES = ('google', 'yandex', 'bing')

# translators-package language-code mapping (asset code -> engine code)
TLANG = {'fil':'tl','jw':'jw','nb':'no','pt-BR':'pt','zh-CN':'zh-Hans','zh-TW':'zh-Hant','he':'he','sr':'sr','tl':'tl'}

# Values that are brands/acronyms/symbols and must stay byte-identical in every locale.
KEEP = {'DNS', 'DoH', 'IPv4', 'IPv6', 'QUIC', 'TLS', 'VPN', 'SNI', 'OOB', 'OOB SNI',
        'GitHub', 'JSON', 'PIN', 'ID', 'DPI Mobile', 'PASS', 'FAIL', 'KB', 'MB'}

def placeholders(s):
    return sorted(re.findall(r'\{(\w+)\}|%(?:\d+\$)?[sdif]', s or ''))

def translatable(v):
    if v in KEEP:
        return False
    if not any(c.isalpha() for c in v):
        return False
    words = re.findall(r'[A-Za-z]{3,}', v)
    if not words:
        return False
    # Pure acronym/brand strings (DOMINANTLY uppercase tokens) stay as-is.
    alpha = [c for c in v if c.isalpha()]
    if alpha and sum(c.isupper() for c in alpha) / len(alpha) > 0.8:
        return False
    return True

def t_batch(texts, target):
    """Translate a list of strings as one joined payload. Returns list or None."""
    joined = SEP.join(texts)
    for engine in ENGINES:
        try:
            r = ts.translate_text(joined, to_language=target, translator=engine)
            if not isinstance(r, str) or not r.strip():
                continue
            parts = [p.strip() for p in r.split(SEP.strip())] if SEP.strip() in r else None
            if parts is None:
                # engines sometimes normalise the separator line; fall back to line split
                lines = r.splitlines()
                if len(lines) == len(texts) * 2 - 1 and all('№9' in lines[i] for i in range(1, len(lines), 2)):
                    parts = [lines[i] for i in range(0, len(lines), 2)]
                else:
                    continue
            if len(parts) != len(texts):
                continue
            if any(placeholders(a) != placeholders(b) for a, b in zip(texts, parts)):
                continue
            return parts
        except Exception:
            time.sleep(1)
    return None

def t_one(text, target):
    parts = t_batch([text], target)
    if parts:
        return parts[0]
    for engine in ENGINES:
        try:
            r = ts.translate_text(text, to_language=target, translator=engine)
            if isinstance(r, str) and r.strip() and placeholders(text) == placeholders(r):
                return r.strip()
        except Exception:
            time.sleep(1)
    return text

def translate_lang(code):
    path = os.path.join(I18N, f'{code.lower()}.json')
    existing = {}
    if os.path.exists(path):
        existing = json.load(open(path, encoding='utf-8'))

    todo = []
    for k, v in EN.items():
        if k in SKIP:
            continue
        cur = existing.get(k)
        if cur is None:
            todo.append(k)
        elif not isinstance(cur, str) or not cur.strip():
            todo.append(k)
        elif placeholders(cur) != placeholders(v):
            todo.append(k)
        elif cur == v and translatable(v):
            todo.append(k)

    if not todo:
        print(code, 'complete', len(existing), flush=True)
        return True

    target = TLANG.get(code, code.split('-')[0])
    print(code, 'todo', len(todo), 'target', target, flush=True)
    out = dict(existing)
    # Pack todo strings into ~1600-char chunks to limit round trips while keeping
    # the separator unambiguous for the engine.
    chunks, chunk, size = [], [], 0
    for k in todo:
        v = EN[k]
        if chunk and size + len(v) > 1600:
            chunks.append(chunk); chunk, size = [], 0
        chunk.append(k); size += len(v) + len(SEP)
    if chunk:
        chunks.append(chunk)

    for ci, keys in enumerate(chunks):
        texts = [EN[k] for k in keys]
        parts = t_batch(texts, target)
        if parts is None:
            parts = [t_one(t, target) for t in texts]
        for k, val in zip(keys, parts):
            out[k] = val if val and val.strip() else EN[k]
        print(code, f'chunk {ci+1}/{len(chunks)}', flush=True)
        time.sleep(0.3)

    out['languageCode'] = code.lower()
    # Reorder to EN key order, filling anything unexpected with English.
    final = {k: out.get(k, EN[k]) for k in EN}
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(final, f, ensure_ascii=False, indent=2)
    print(code, 'ok', flush=True)
    return True

def translate_notes(job):
    """Translate the items of one release into one language. Returns None for a language that failed."""
    code, items = job
    target = TLANG.get(code, code.split('-')[0])
    parts = t_batch(items, target) or [t_one(t, target) for t in items]
    parts = [' '.join(p.split()) for p in parts]
    return code.lower(), None if any(not p or p == t for p, t in zip(parts, items)) else parts

def translate_release_notes(version):
    """Fill the missing languages of release-notes/<version>.json from its handwritten "en" items."""
    path = os.path.join(os.path.dirname(ROOT), 'release-notes', f'{version}.json')
    notes = json.load(open(path, encoding='utf-8'))
    missing = [c for c in CODES if c.lower() not in notes]
    with Pool(8) as pool:
        for code, items in pool.imap_unordered(translate_notes, [(c, notes['en']) for c in missing]):
            if items:
                notes[code] = items
            else:
                print(code, 'failed', flush=True)
    first = [c for c in ('en', 'tr') if c in notes]
    ordered = {c: notes[c] for c in first + sorted(set(notes) - set(first))}
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(ordered, f, ensure_ascii=False, indent=2)
        f.write('\n')
    print(version, len(ordered), 'languages', flush=True)

if __name__ == '__main__':
    if sys.argv[1:2] == ['--release-notes']:
        translate_release_notes(sys.argv[2])
        sys.exit()
    langs = sys.argv[1:] or CODES
    for c in langs:
        try:
            translate_lang(c)
        except Exception as e:
            print(c, 'fail', repr(e)[:200], flush=True)
