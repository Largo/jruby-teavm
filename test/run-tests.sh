#!/bin/bash
# run-tests.sh [dist-dir]: open dist/index.html in headless Chromium (127.0.0.1 only), wait for JRuby to boot,
# evaluate every case of test/cases.json through window.jrubyEval and check stdout / errors.
# SKIP_BLOCKING=1 skips the cases marked "blocking" (Fiber/Thread; they crash TeaVM's wasm-gc coroutines).
here=$(cd "$(dirname "$0")/.." && pwd)
dist=${1:-$here/dist}
cases=$(python3 -c 'import json,sys,os;c=json.load(open(sys.argv[1]));print(json.dumps([x for x in c if not (os.environ.get("SKIP_BLOCKING") and x.get("blocking"))]))' "$here/test/cases.json")
js="(async () => { const cases = $cases; const results = []; if (window.__jrubyReady) for (const c of cases) { const t = performance.now(); const r = await Promise.race([window.jrubyEval(c.code), new Promise(ok => setTimeout(() => ok({out: '', result: null, error: 'timeout (30 s)'}), 30000))]); r.ms = Math.round(performance.now() - t); results.push(r); } return { bootMs: window.__jrubyBootMs, error: window.__jrubyError || null, results }; })()"
/root/workspace/jruby-teavm/shared/bin/browser-run "$dist" --page index.html --done-global __jrubyReady --timeout 180000 \
  --idle 600000 --eval "$js" --json > "$here/build/test-result.json"
rc=$?
python3 - "$here/test/cases.json" "$here/build/test-result.json" "$rc" <<'PY'
import json, re, sys
import os
cases = [x for x in json.load(open(sys.argv[1])) if not (os.environ.get('SKIP_BLOCKING') and x.get('blocking'))]
res = json.load(open(sys.argv[2]))
ev = res.get('eval') or {}
print(f"browser-run status={res.get('status')} rc={sys.argv[3]} elapsed={res.get('elapsedMs', res.get('elapsed'))}")
for e in res.get('events', []):
    if e.get('type') in ('pageerror', 'console.error', 'error'):
        print('  [%s] %s' % (e.get('type'), str(e.get('text', e))[:300]))
print(f"boot (fetch+parse+mount+boot): {ev.get('bootMs')} ms")
if ev.get('error'): print('BOOT ERROR', ev['error'])
results = ev.get('results') or []
fails = 0
for c, r in zip(cases, results + [None] * (len(cases) - len(results))):
    ok = r is not None
    if ok and 'out' in c: ok = r['out'] == c['out'] and not r['error']
    if ok and 'error_re' in c: ok = bool(r['error'] and re.search(c['error_re'], r['error']))
    fails += not ok
    got = 'no result' if r is None else (r['out'] + ('' if not r['error'] else ' ERROR ' + r['error'].splitlines()[0]))
    print(('PASS' if ok else 'FAIL') + f"  {c['name']:<40} {('%d ms' % r['ms']) if r else ''}" + ('' if ok else f"\n      expected {c.get('out', c.get('error_re'))!r}\n      got      {got!r}"))
print(f"{len(cases) - fails}/{len(cases)} passed")
sys.exit(1 if fails else 0)
PY
