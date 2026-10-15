#!/bin/bash
# errs.sh: summarize javac errors from build/javac.log
cd /root/workspace/jruby-teavm/attempt-srcfork-stdlib
grep 'error:' -A1 build/javac.log | sed 's|/root/workspace/jruby-teavm/attempt-srcfork-stdlib/src/||' | grep -v '^--' | paste - - | cut -c1-${W:-220} | head -${N:-80}; echo "total: $(grep -c error: build/javac.log)"
