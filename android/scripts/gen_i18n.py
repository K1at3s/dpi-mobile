import json, re, os, sys

ROOT = os.path.dirname(os.path.dirname(__file__))
SRC = os.path.join(ROOT, 'app', 'src', 'main', 'java', 'com', 'k1at3s', 'dpimobile', 'ui', 'i18n', 'DpiMobileStrings.kt')
OUT = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'i18n')
os.makedirs(OUT, exist_ok=True)

text = open(SRC, encoding='utf-8').read()

def extract(obj_name):
    m = re.search(rf'val {obj_name} = DpiMobileStrings\((.*?)\n\)', text, re.S)
    if not m:
        return None
    block = m.group(1)
    # match field = "..." including escaped quotes and multiline? strings are single-line in this file
    pairs = re.findall(r'^\s*(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"\s*,?\s*$', block, re.M)
    return {k: bytes(v, 'utf-8').decode('unicode_escape') for k, v in pairs}

en = extract('EnglishStrings')
tr = extract('TurkishStrings')
if not en or not tr:
    print('extract failed', bool(en), bool(tr)); sys.exit(1)
for code, data in [('en', en), ('tr', tr)]:
    with open(os.path.join(OUT, f'{code}.json'), 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
print('en', len(en), 'tr', len(tr))
