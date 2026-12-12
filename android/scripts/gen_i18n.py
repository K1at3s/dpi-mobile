import json, re, os, sys

ROOT = os.path.dirname(os.path.dirname(__file__))
SRC = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'k1at3s', 'dpimobile', 'ui', 'i18n', 'DpiMobileStrings.kt')
OUT = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'i18n')
os.makedirs(OUT, exist_ok=True)

text = open(SRC, encoding='utf-8').read()

def dec(x):
    out = []
    i = 0
    while i < len(x):
        c = x[i]
        if c == '\\' and i + 1 < len(x):
            n = x[i+1]
            mp = {'n': '\n', 't': '\t', 'r': '\r', '"': '"', "'": "'", '\\': '\\'}
            if n == 'u':
                out.append(chr(int(x[i+2:i+6], 16)))
                i += 6
                continue
            out.append(mp.get(n, n))
            i += 2
            continue
        out.append(c)
        i += 1
    return ''.join(out)

PAIR = re.compile(r'"((?:[^"\\]|\\.)*)"\s+to\s+"((?:[^"\\]|\\.)*)"')

def extract(obj_name, end_marker=None):
    start = text.index(f'val {obj_name} = DpiMobileStrings(')
    end = text.index(end_marker, start) if end_marker else len(text)
    block = text[start:end]
    # The field getters above the maps contain no `"k" to "v"` pairs, so scanning the
    # whole block from the object start is safe; pairs only exist inside mapOf(...).
    return {dec(m.group(1)): dec(m.group(2)) for m in PAIR.finditer(block)}

en = extract('EnglishStrings', 'val TurkishStrings')
tr = extract('TurkishStrings')
if not en or not tr:
    print('extract failed', bool(en), bool(tr)); sys.exit(1)
for code, data in [('en', en), ('tr', tr)]:
    with open(os.path.join(OUT, f'{code}.json'), 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
print('en', len(en), 'tr', len(tr))
if set(en) != set(tr):
    print('KEY MISMATCH en-only:', sorted(set(en) - set(tr))[:20])
    print('KEY MISMATCH tr-only:', sorted(set(tr) - set(en))[:20])
    sys.exit(1)
