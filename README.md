# JRuby in the browser (TeaVM): source-fork build

JRuby 10.1.2.0 (Ruby 4.0.0), compiled to JavaScript with TeaVM 0.16.0. It runs as the real JRuby interpreter
in the page, with the pure-Ruby standard library mounted from a zip into TeaVM's in-memory file system.
`require 'set'`, `'ostruct'`, `'erb'`, `'date'`, `'stringio'`, `'strscan'`, `'forwardable'`, `'shellwords'`
and others work. Ruby code can also call Java, for a fixed list of Java classes chosen at build time (JDK basics
and a demo class, see [Java integration](#java-integration-ruby-calling-java)), which CRuby and ruby.wasm
cannot do. A WebAssembly GC build also boots (see Known gaps).

The approach is upstream-friendly. It is a patch against JRuby's own core sources (`jruby-teavm.patch`, plus
`jruby-teavm.prune.txt` listing the deleted files), compiled with plain `javac` and JRuby's own annotation
processor. No Maven and no bytecode rewriting are involved. The gaps in TeaVM's JDK emulation are filled in
`compat-src/` and `compat-ext/`, and four dependency classes are patched in `deps-patches/`.

## Reproduce

```bash
setup/fetch.sh --test       # once: downloads the inputs into ./shared (jars, JRuby + TeaVM sources, Playwright)
./build.sh --fresh          # pristine JRuby 10.1.2.0 sources + patch -> dist/   (about 3.5 min)
./build.sh --fresh --wasm   # also the WebAssembly GC variant in dist/wasm/
test/run-tests.sh           # headless Chromium on 127.0.0.1, checks the cases in test/cases.json
python3 -m http.server -b 127.0.0.1 -d dist 8080   # then open http://127.0.0.1:8080/ (REPL page)
                                                   # or http://127.0.0.1:8080/java.html (Ruby calling Java)
```

After `setup/fetch.sh` the build needs no network access. The inputs live in `./shared` (or wherever `SHARED=` points):
the JRuby source tag, the jruby-base and dependency jars, jruby-stdlib, and the TeaVM CLI. Fetching needs JDK 21,
gradle, git, curl and unzip (plus npm for `--test`); building needs JDK 21 and python3. Heaps are capped (`javac -J-Xmx4g`,
`TEAVM_XMX=6g`).

`dist/` contains:

| File | Size | |
|---|---|---|
| `jruby.js` | 20.4 MB (3.1 MB gzip) | ES module, minified. Exports `main`, `mountZip`, `bootAsync`, `rubyEvalAsync`, `boot`, `rubyEval` |
| `stdlib.zip` | 2.0 MB | kernel `.rb` files, pure-Ruby stdlib and a few bundled gems (ostruct, logger, prime, matrix, ...), jcodings tables, joda tz data |
| `index.html` | | REPL: textarea, Run button (Ctrl+Enter), output |
| `java.html` | | Ruby calling Java: preset snippets, editable code, output, a canvas for the Java-computed Mandelbrot |
| `java-classes.txt` | | the Java class list of the build (shown on `java.html`) |
| `smoke.html` | | `smoke.html?code=...` evaluates one snippet and logs the result |
| `wasm/` | 42.2 MB `jruby.wasm` (9.3 MB gzip) | optional (`--wasm`). Same API, page uses the synchronous calls |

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

## Java integration (Ruby calling Java)

JRuby's own Java integration (`org.jruby.javasupport`, proxies, overload resolution, conversions) runs in the
page for the classes listed in `java-classes.txt`:

```ruby
require 'java'           # optional: java.*, Java::, java_import also load the integration on first use (~0.2 s)
list = java.util.ArrayList.new([5, 3, 9])
java.util.Collections.sort(list) { |a, b| b <=> a }   # a Ruby block as a java.util.Comparator
p list.to_a                                           # => [9, 5, 3]   (Java collections are Enumerable)

java_import java.math.BigDecimal
puts BigDecimal.new("0.1").add(BigDecimal.new("0.2")) # => 0.3

m = Java::Demo::Mandelbrot.new(72, 24)                # a Java class compiled into this build (demo-src/)
m.render { |y, row| puts row.map { |n| n > 20 ? "#" : "." }.join }   # Java calls the block for every row

begin
  java.lang.Integer.parseInt("forty-two")
rescue java.lang.NumberFormatException => e           # Java exceptions are rescuable
  puts e.class                                        # => Java::JavaLang::NumberFormatException
end
```

Covered by `test/cases.json` (the `java:` cases) and by the presets of `java.html`: `java.util.ArrayList.new`,
`java_import`, `Java::JavaLang::StringBuilder`, constructors and static/instance methods with JRuby's overload
resolution, static fields (`java.lang.Integer::MAX_VALUE`), conversion of String, Integer, Float, true/false and
nil both ways (BigInteger results become Ruby Integers, as on the JVM), collections as Enumerable (`each`, `map`,
`each_pair`, `to_a`, `[]`), Java exceptions (`rescue java.lang.ArithmeticException => e`, a bare `rescue`, uncaught
ones reported as `Java::JavaLang::X: message`), BigDecimal/BigInteger arithmetic, `AtomicLong`, Java arrays
(`[1, 2].to_java(:int)`, `Java::int[3, 4].new`), `java.lang.System.out.println` (into the page output), blocks
and procs where a Java interface is expected (`Collections.sort(list) { }`, `forEach { }`, `computeIfAbsent { }`),
`Iface.impl { }`, Ruby classes that `include` a Java interface, and Java code calling those Ruby objects back.
The same 20 cases also pass on wasm-gc.

How it works:

* **Class list** `java-classes.txt`: one binary class name per line, optionally followed by the names of the
  members to expose (`java.lang.System currentTimeMillis getProperty ...`). `scripts/gen-registry.sh` turns it
  into `org.jruby.gen.JavaClassRegistryImpl`, a switch from name to class literal that JRuby finds through
  `ServiceLoader` (`org.jruby.javasupport.JavaClassRegistry`, like the populator registry). With a registry
  installed, `JavaSupport.loadJavaClass` loads only those classes (closed world).
* **Reflection metadata** `teavm-plugin/jrubyweb/teavm/JavaClassesPolicy` is a TeaVM `ReflectionPolicy`: for every
  listed class and all its superclasses and superinterfaces, the public constructors, methods and fields become
  reflectable, so JRuby's unchanged reflective binding (`MethodGatherer`, `Method.invoke`,
  `Constructor.newInstance`, `Field.get`) works. Every listed interface also gets a java.lang.reflect.Proxy class,
  generated at build time for the interface list JRuby uses (`[Iface, RubyObjectHolderProxy]`).
* **Ruby implementations of Java interfaces** (blocks, `Iface.impl`, `include Iface`) go through
  java.lang.reflect.Proxy (`jruby.interfaces.useProxy`), so the runtime bytecode generators stay pruned.
* **Lazy loading**: the integration is not loaded at boot (it costs about 0.2 s). `require 'java'` (a two-line
  `java.rb` in stdlib.zip), the `Java` constant (autoload) and stubs for `Kernel#java`/`javax`/`javafx`/`com`/`org`
  and `java_import` (in `jrubyweb.Main`) load it.
* TeaVM fixes needed on the way (all small, see NOTES.md): `Method.invoke`/`Constructor.newInstance` wrap
  exceptions in InvocationTargetException, `Class.getPackage()` without the trailing dot, a JS-runtime default for
  `Class.getDeclaredClasses()` (scripts/teavm.sh), dependency modelling of `getEnclosingClass`/`getDeclaringClass`
  (`teavm-plugin/.../JavaIntegrationPlugin`), and a few missing JDK methods (`Method.isDefault`,
  `Array.newInstance(Class, int...)`, `ClassLoader.loadClass`, ...).

**Adding a class**: append its binary name to `java-classes.txt` (nested classes with `$`, e.g.
`java.util.Map$Entry`), put your own Java sources under `demo-src/` (any package; they are compiled with JRuby)
and run `./build.sh`. The class must exist in TeaVM's class library (it has no `java.time`, so
`java.time.LocalDate` is not available). Each class costs size: its public methods are compiled in. The
integration itself adds 1.7 MB to `jruby.js` (0.2 MB gzip), the 48 classes of the list as first measured another 0.55 MB
(0.1 MB gzip); `jruby.wasm` grows by 8.3 MB (1.6 MB gzip) in all.

**Limits**:
* Only listed classes can be loaded by name: `java.util.LinkedList` raises NameError ("not in this build's
  java-classes.txt"). Objects of other classes returned by Java code still work through their listed supertypes
  and interfaces.
* No Ruby subclasses of Java classes (`class Foo < java.util.ArrayList` needs a class generated at runtime).
* A Ruby object can implement one listed Java interface. A block passed where an unlisted interface is expected
  (`list.removeIf { }` wants `java.util.function.Predicate`), or a class that includes two interfaces, raises
  TypeError ("cannot implement ... in Ruby"): there is no precompiled proxy for it. Calling an interface default
  method (`comparator.reversed`) on a Ruby implementation raises TypeError. As in JRuby, `Iface.impl { }` also
  routes default methods to the block (`Iface.impl(:compare) { }` limits it to the named ones).
* TeaVM natives: on JS, methods with a generated body work (`Math.sqrt`), inlined intrinsics do not
  (`Double.isNaN`); wasm-gc reflects no native method (so `Math.sqrt` is missing there).
* No Java serialization (Marshal of Java objects), no `$CLASSPATH`, TeaVM's `String.format` lacks `%n`, and TeaVM's
  exception messages differ from the JDK's.

## Test output (headless Chromium 148, `test/run-tests.sh`, production `jruby.js`, from a `--fresh` build)

```
browser-run status=ok rc=0 elapsed=5683
boot (fetch+parse+mount+boot): 3328 ms
PASS  puts 1+1                                 56 ms
PASS  map                                      10 ms
PASS  fib(20)                                  284 ms
PASS  class + method                           6 ms
PASS  hash                                     4 ms
PASS  raise/rescue                             6 ms
PASS  RUBY_VERSION                             6 ms
PASS  utf-8 upcase                             20 ms
PASS  require set                              16 ms
PASS  require ostruct                          136 ms
PASS  require erb                              231 ms
PASS  uncaught error is reported               6 ms
PASS  string formatting                        21 ms
PASS  bignum                                   8 ms
PASS  regexp                                   8 ms
PASS  struct + sort_by                         12 ms
PASS  Comparable/Enumerable                    10 ms
PASS  Time/strftime                            21 ms
PASS  require json-less stdlib (shellwords)    27 ms
PASS  StringIO                                 18 ms
PASS  File in VFS                              20 ms
PASS  Enumerator#next (fiber)                  141 ms
PASS  Fiber                                    129 ms
PASS  Thread#value                             18 ms
PASS  Data + pattern matching                  17 ms
PASS  Marshal round trip                       13 ms
PASS  floats                                   9 ms
PASS  require date                             188 ms
PASS  require strscan                          8 ms
PASS  require forwardable/delegate             39 ms
PASS  time zones (joda tz data)                18 ms
PASS  Queue#pop waits for producer             33 ms
PASS  Mutex held across sleep                  41 ms
PASS  ConditionVariable                        18 ms
PASS  Thread#wakeup                            30 ms
PASS  Thread.main is the eval thread           7 ms
PASS  sleep with timeout                       62 ms
PASS  java: loads on first use                 170 ms
PASS  java: JRUBY_VERSION + java.vendor        15 ms
PASS  java: ArrayList is Enumerable            13 ms
PASS  java: java_import HashMap, each_pair     24 ms
PASS  java: overloads + static calls           31 ms
PASS  java: Ruby <-> Java conversions          15 ms
PASS  java: rescue Java exceptions             25 ms
PASS  java: uncaught Java exception            6 ms
PASS  java: class not in java-classes.txt      7 ms
PASS  java: BigDecimal + BigInteger            16 ms
PASS  java: TreeMap keeps keys sorted          18 ms
PASS  java: blocks as Java interfaces          44 ms
PASS  java: Iface.impl + include Iface         22 ms
PASS  java: demo.Mandelbrot calls a Ruby block 37 ms
PASS  java: AtomicLong                         10 ms
PASS  java: Java arrays                        17 ms
PASS  java: System.out goes to the output      12 ms
PASS  java: no Ruby subclasses of Java classes 9 ms
PASS  java: Map#forEach, merge, compute        16 ms
PASS  java: unlisted interface: clear error    10 ms
57/57 passed
```

wasm-gc (`SKIP_BLOCKING=1 test/run-tests.sh dist/wasm`, which skips the 8 blocking cases):

```
boot (fetch+parse+mount+boot): 1744 ms
49/49 passed
```

**Timing** on this box (headless Chromium 148, shared CPU):
* The page is ready in 2.9 to 3.3 s. That covers fetching and parsing the 20 MB `jruby.js`, mounting the
  1347-file `stdlib.zip` (about 0.4 s) and `Ruby.newInstance` (1.0 to 1.5 s). The Java integration is not part
  of it; its first use costs about 0.2 s (`java.html` loads it right after boot).
* After that, `puts 1+1` takes 35 ms, `fib(20)` about 230 ms, and the first `require 'erb'` about 270 ms.
  Compiling the Java integration in costs plain Ruby code a little speed: `fib(24)` took 0.68 to 0.75 s here
  against 0.63 to 0.71 s for a build of the `main` branch in the same session (noisy, shared machine).
* A full `./build.sh --fresh --wasm` takes about 5 min (javac about 1 min, TeaVM JS and wasm-gc about
  140 s each: the reflection analysis that the Java integration brings in roughly tripled TeaVM's time).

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
6. **Java integration** for a build-time class list: reflection metadata and Proxy classes from a TeaVM
   ReflectionPolicy, a generated class registry, java.lang.reflect.Proxy for Ruby implementations of interfaces.
7. **Launcher** `jrubyweb.Main`: sets properties, unpacks `stdlib.zip` with `java.util.zip`, then boots and
   evaluates on the "ruby-main" thread.

`NOTES.md` has the full list of patches, the error count per TeaVM round and every runtime fix.

## Known gaps

* Java integration covers only the classes of `java-classes.txt`, with the limits listed above. There are no
  subprocesses, no sockets, no FFI, no `IO.pipe` and no signals. Digest, OpenSSL, JSON, Psych and Ripper are not
  included. Each of these raises NotImplementedError or LoadError.
* Ruby threads are TeaVM green threads. They are cooperative: a thread switches only when it blocks or sleeps.
* Ruby backtraces show `file:line:in 'name'` but lack the `block in` and `<class:...>` labels.
* Production builds must use TeaVM's default optimization level. `-O 2` miscompiles a few paths.
* wasm-gc runs all non-blocking code: 49 of 49 test cases (including the 20 Java cases) pass through the
  synchronous API. Any thread suspension, such as Fiber, Queue or sleep, crashes inside TeaVM 0.16.0's wasm
  coroutine runtime (`Fiber.reversePush` stack overflow). The REPL pages use the JS build.
* The first `require` of a big library parses Ruby source in the interpreter. `require 'erb'` takes about 0.2 s.

## License

`src/` and `ruby/` (once built) and `jruby-teavm.patch` are derived from JRuby, which is tri-licensed
EPL-2.0 / GPL-2.0 / LGPL-2.1; see `COPYING.jruby`. TeaVM is Apache-2.0.
