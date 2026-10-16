# JRuby in the browser (TeaVM): source-fork build

JRuby 10.1.2.0 (Ruby 4.0.0), compiled to JavaScript with TeaVM 0.16.0. It runs as the real JRuby interpreter
in the page, with the pure-Ruby standard library mounted from a zip into TeaVM's in-memory file system.
`require 'set'`, `'ostruct'`, `'erb'`, `'date'`, `'stringio'`, `'strscan'`, `'forwardable'`, `'shellwords'`
and others work. A WebAssembly GC build also boots (see Known gaps).

The approach is upstream-friendly. It is a patch against JRuby's own core sources (`jruby-teavm.patch`, plus
`jruby-teavm.prune.txt` listing the deleted files), compiled with plain `javac` and JRuby's own annotation
processor. No Maven and no bytecode rewriting are involved. The gaps in TeaVM's JDK emulation are filled in
`compat-src/` and `compat-ext/`, and four dependency classes are patched in `deps-patches/`.

## Reproduce

```bash
cd /root/workspace/jruby-teavm/attempt-srcfork-stdlib
./build.sh --fresh          # pristine JRuby 10.1.2.0 sources + patch -> dist/   (about 2 min)
./build.sh --fresh --wasm   # also the WebAssembly GC variant in dist/wasm/
test/run-tests.sh           # headless Chromium on 127.0.0.1, checks the cases in test/cases.json
python3 -m http.server -b 127.0.0.1 -d dist 8080   # then open http://127.0.0.1:8080/ (REPL page)
```

No network access is needed. Inputs come from `/root/workspace/jruby-teavm/shared`: the JRuby source tag, the jruby-base and dependency jars,
jruby-stdlib, and the TeaVM CLI. It needs JDK 21 and python3. Heaps are capped (`javac -J-Xmx4g`,
`TEAVM_XMX=6g`).

`dist/` contains:

| File | Size | |
|---|---|---|
| `jruby.js` | 18.1 MB (2.8 MB gzip) | ES module, minified. Exports `main`, `mountZip`, `bootAsync`, `rubyEvalAsync`, `boot`, `rubyEval` |
| `stdlib.zip` | 2.0 MB | kernel `.rb` files, pure-Ruby stdlib and a few bundled gems (ostruct, logger, prime, matrix, ...), jcodings tables, joda tz data |
| `index.html` | | REPL: textarea, Run button (Ctrl+Enter), output |
| `smoke.html` | | `smoke.html?code=...` evaluates one snippet and logs the result |
| `wasm/` | 33.9 MB `jruby.wasm` (7.7 MB gzip) | optional (`--wasm`). Same API, page uses the synchronous calls |

## Using it from JavaScript

```js
const jr = await import('./jruby.js');
const call = (f, ...a) => new Promise(r => f(...a, json => r(JSON.parse(json))));
jr.main([]);                                              // system properties for JRuby
jr.mountZip(new Int8Array(await (await fetch('stdlib.zip')).arrayBuffer()), '/jruby');
await call(jr.bootAsync);                                 // {description: "jruby 10.1.2.0 (4.0.0) ..."}, about 1 s
await call(jr.rubyEvalAsync, 'puts 1 + 1');               // {out: "2\n", result: "nil", error: null}
```

`bootAsync` and `rubyEvalAsync` queue work for one long-lived TeaVM green thread, "ruby-main", which is
Ruby's `Thread.main`. Requests run in order. Running on a thread is what lets Fiber, `Enumerator#next`,
`Thread`, `Queue`, `Mutex`, `ConditionVariable` and `sleep` block. `boot()` and `rubyEval(code)` are
synchronous variants that run on the caller's JS turn, for code that never blocks.

## Test output (headless Chromium 148, `test/run-tests.sh`, production `jruby.js`, from a `--fresh` build)

```
browser-run status=ok rc=0 elapsed=4522
boot (fetch+parse+mount+boot): 2749 ms
PASS  puts 1+1                                 37 ms
PASS  map                                      7 ms
PASS  fib(20)                                  256 ms
PASS  class + method                           6 ms
PASS  hash                                     4 ms
PASS  raise/rescue                             6 ms
PASS  RUBY_VERSION                             6 ms
PASS  utf-8 upcase                             18 ms
PASS  require set                              13 ms
PASS  require ostruct                          88 ms
PASS  require erb                              214 ms
PASS  uncaught error is reported               7 ms
PASS  string formatting                        20 ms
PASS  bignum                                   8 ms
PASS  regexp                                   7 ms
PASS  struct + sort_by                         10 ms
PASS  Comparable/Enumerable                    10 ms
PASS  Time/strftime                            22 ms
PASS  require json-less stdlib (shellwords)    30 ms
PASS  StringIO                                 17 ms
PASS  File in VFS                              18 ms
PASS  Enumerator#next (fiber)                  138 ms
PASS  Fiber                                    129 ms
PASS  Thread#value                             18 ms
PASS  Data + pattern matching                  16 ms
PASS  Marshal round trip                       12 ms
PASS  floats                                   9 ms
PASS  require date                             172 ms
PASS  require strscan                          8 ms
PASS  require forwardable/delegate             40 ms
PASS  time zones (joda tz data)                21 ms
PASS  Queue#pop waits for producer             33 ms
PASS  Mutex held across sleep                  41 ms
PASS  ConditionVariable                        19 ms
PASS  Thread#wakeup                            30 ms
PASS  Thread.main is the eval thread           8 ms
PASS  sleep with timeout                       63 ms
37/37 passed
```

wasm-gc (`SKIP_BLOCKING=1 test/run-tests.sh dist/wasm`, which skips the 8 blocking cases):

```
boot (fetch+parse+mount+boot): 1605 ms
29/29 passed
```

**Timing** on this box (headless Chromium 148, shared CPU):
* The page is ready in 2.7 to 3.2 s. That covers fetching and parsing the 18 MB `jruby.js`, mounting the
  1346-file `stdlib.zip` (about 0.4 s) and `Ruby.newInstance` (1.0 to 1.5 s).
* After that, `puts 1+1` takes 35 ms, `fib(20)` about 230 ms, and the first `require 'erb'` about 270 ms.
* A full `./build.sh --fresh --wasm` takes 2 min 11 s (javac about 30 s, TeaVM JS about 50 s, wasm-gc about 45 s).

## How it works (short)

1. **Prune** what cannot work in a browser: the JVM bytecode JIT (`ir/targets`, `compiler/*`), invokedynamic
   support, JMX, embed/JSR223/OSGi, FFI, sockets, Java class generation and `main`. This removes 301 files.
   `JITCompiler`, `ShellLauncher`, `SelectExecutor`, `FilenoUtil`, `ClasspathLauncher` and `RubyObjectSpecializer`
   stay as small facades.
2. **Remove `java.lang.invoke`**: VarHandles become plain fields, and `StaticScope.construct` builds a
   `ManyVarsDynamicScope` directly instead of a generated scope class. SwitchPoint invalidators become object
   identity, and the lock-free `NonBlockingHashMapLong` is backed by a HashMap.
3. **Bind methods without reflection.** JRuby's own `AnnotationBinder` and `InvokerGenerator` pregenerate the
   `$POPULATOR`/`$INVOKER$` classes. A generated `PopulatorRegistry` (switch over class names, found through
   `ServiceLoader`, which TeaVM resolves at compile time) replaces `getResource` and `Class.forName`. Extension
   libraries come from a static `BuiltinExtensions` table.
4. **IO on TeaVM's VFS**: a RandomAccessFile-backed `FileChannel`, stream-based stdio, `Channels` and NIO
   channel types in compat. `uri:classloader:` maps onto `/jruby/classpath` in the VFS.
5. **Threads**: real blocking locks, conditions and semaphores for TeaVM green threads (`TCompatParker`), plus
   fixes for TeaVM 0.16.0 thread-identity bugs in `ArrayBlockingQueue` and `Thread`.
6. **Launcher** `jrubyweb.Main`: sets properties, unpacks `stdlib.zip` with `java.util.zip`, then boots and
   evaluates on the "ruby-main" thread.

`NOTES.md` has the full list of patches, the error count per TeaVM round and every runtime fix.

## Known gaps

* There is no Java integration (`java_import`, Java proxies), no subprocesses, no sockets, no FFI, no `IO.pipe`
  and no signals. Digest, OpenSSL, JSON, Psych and Ripper are not included. Each of these raises
  NotImplementedError or LoadError.
* Ruby threads are TeaVM green threads. They are cooperative: a thread switches only when it blocks or sleeps.
* Ruby backtraces show `file:line:in 'name'` but lack the `block in` and `<class:...>` labels.
* Production builds must use TeaVM's default optimization level. `-O 2` miscompiles a few paths.
* wasm-gc runs all non-blocking code: 29 of 29 test cases pass through the synchronous API. Any thread
  suspension, such as Fiber, Queue or sleep, crashes inside TeaVM 0.16.0's wasm coroutine runtime
  (`Fiber.reversePush` stack overflow). The REPL page uses the JS build.
* The first `require` of a big library parses Ruby source in the interpreter. `require 'erb'` takes about 0.2 s.
