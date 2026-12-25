import concurrent.futures, gzip, hashlib, json, os, re, subprocess, sys, urllib.request
sys.argv = ['x']
src = open('tools/publish.py').read().replace("__file__", "'tools/publish.py'").replace("if __name__ == '__main__':", "if False:")
exec(compile(src, 'tools/publish.py', 'exec'))
i, n, every = int(os.environ['SHARD']), int(os.environ['SHARDS']), int(os.environ['EVERY'])
get = lambda u: (lambda b: gzip.decompress(b) if b[:2] == b'\x1f\x8b' else b)(urllib.request.urlopen(urllib.request.Request(u, headers={'User-Agent': 'exia-mihon-converter'}), timeout=60).read())
state = json.loads(get(f'{MIRROR}/{REPO}/state.json'))
rows = sorted((r for r in read_index()[1] if r['jar'] and r['lib'].startswith('1.') and re.search(r'(hotcomics|webofcomics|en\.jnovel|en\.bookwalker|galaxscanlator|merlinscans|paradoxscans|siyahmelek|korelimanga|meosss|mgreadio|ragnarscans|mangadrama|mangaruhu|sangchanhteam|dumanwu|rumanhua|rumanhuaunoriginal|hanabimanga|thedrawplay|mangaruu|soraraw|tsukicomics|tr\.mangatr|ebookjapan)$', r['pkg'])), key=lambda r: r['pkg'])[i::n]
os.makedirs(WORK + '/jars', exist_ok=True)
def fetch(r):
    p = os.path.join(WORK, 'jars', r['jar'].rsplit('/', 1)[1]); urllib.request.urlretrieve(r['jar'], p); return p
with concurrent.futures.ThreadPoolExecutor(8) as ex: jars = list(ex.map(fetch, rows))
build_runtime(); subprocess.run(['harness/setup.sh'], check=True, stdout=subprocess.DEVNULL)
out, results = translate(jars, 4)
js = [os.path.join(out, os.path.basename(j)[:-4] + '.js') for j in jars]
have = [f for f in js if os.path.exists(f) and os.path.getsize(f)]
broken = check(have, 4)
def line(d): print('CMP\t' + json.dumps(d, ensure_ascii=False), flush=True)
STEPS = ['popular', 'search', 'details', 'chapters', 'pages', 'image']
def host(f, **env):
    try:
        r = subprocess.run(['node', 'harness/host.mjs', f, 'a'], capture_output=True, text=True, timeout=100, env=os.environ | env)
        return json.loads(r.stdout.strip().splitlines()[-1])
    except Exception as e: return {'error': type(e).__name__}
def reach(r): return {s: (r[s].get('error', '')[:120] or r[s].get('count', r[s].get('isImage', True))) for s in STEPS if s in r} or r.get('error')
def one(t):
    k, (r, f) = t
    s = state.get(r['pkg'], {}); name = r['pkg'].split('extension.')[1]
    d = {'pkg': name, 'v': r['versionCode'], 'old': s.get('key', '').split('-')[0] if 'file' in s else None, 'stuck': 'failed' in s}
    if f not in have:
        p = f[:-3] + '.problems.txt'; txt = open(p).read() if os.path.exists(p) else ''
        d |= {'status': 'failed', 'needs': needs(txt), 'why': reasons(txt)[:12]}
    elif f in broken: d |= {'status': 'broken', 'why': broken[f]}
    else:
        d['status'] = 'ok'
        if k % every == 0:
            w = os.path.join(WORK, name); fixed = str(int(time.time() * 1000))
            if d['old']:
                old = w + '.old.js'; open(old, 'wb').write(get(f"{MIRROR}/{REPO}/js/{s['file']}"))
                d['oldLive'] = reach(host(old, RECORD=w + '.tape', OUTPUT=w + '.o1', FIXED_NOW=fixed))
                try:
                    host(f, REPLAY=w + '.tape', OUTPUT=w + '.o2', FIXED_NOW=fixed)
                    a, b = json.load(open(w + '.o1')), json.load(open(w + '.o2'))
                    d['same'] = {s2: a.get(s2) == b.get(s2) for s2 in STEPS if s2 in a or s2 in b}
                    for s2 in STEPS:
                        if a.get(s2) != b.get(s2):
                            x, y = json.dumps(a.get(s2), ensure_ascii=False), json.dumps(b.get(s2), ensure_ascii=False)
                            c = next((q for q in range(min(len(x), len(y))) if x[q] != y[q]), min(len(x), len(y)))
                            d['diff'] = [s2, x[max(0, c - 80):c + 160], y[max(0, c - 80):c + 160]]; break
                except Exception as e: d['same'] = str(e)[:80]
            d['newLive'] = reach(host(f))
    line(d)
with concurrent.futures.ThreadPoolExecutor(5) as ex: list(ex.map(one, enumerate(zip(rows, js))))
