#!/bin/bash
# smoke.sh [code]: rebuild (compile+TeaVM JS), copy into dist/, run smoke.html in headless Chromium
cd /root/workspace/jruby-teavm/attempt-srcfork-stdlib
if [ -z "$NOBUILD" ]; then scripts/round.sh js | grep "errors\|distinct" || exit 1; fi
cp build/out-js/jruby.js* dist/ && cp web/*.html dist/ 2>/dev/null
code=${1:-puts 1 + 1}
q=$(python3 -c 'import sys,urllib.parse;print(urllib.parse.quote(sys.argv[1]))' "$code")
/root/workspace/jruby-teavm/shared/bin/browser-run "dist" --page "smoke.html?code=$q" --timeout 240000 --wait-for 'total|FAILED' 2>&1 | cut -c1-${W:-300} | head -${N:-60}
