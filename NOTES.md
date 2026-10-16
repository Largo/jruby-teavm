# NOTES: JRuby 10.1.2.0 on TeaVM 0.16.0, source-fork approach

Work log of every stub, patch and pruning step, and why. Everything in JRuby's own sources carries a
`// TEAVM:` comment. The JRuby part is in `jruby-teavm.patch` + `jruby-teavm.prune.txt`; dependency changes
are in `deps-patches/deps.patch`; JDK gap fillers for TeaVM are in `compat-src/` and `compat-ext/`.

## Layout of the fix

| Where | What | Why there |
|---|---|---|
| `jruby-teavm.patch` (86 files) | edits to JRuby core + 6 new JRuby classes + launcher | JRuby design issues (invokedynamic, runtime codegen, reflection by name, native IO) |
| `jruby-teavm.prune.txt` (301 files) | deleted areas: JIT backend, JMX, embed/JSR223/OSGi, FFI, sockets, Java codegen, main, ant | not usable in a browser; deleting beats stubbing |
| `compat-src/org/teavm/classlib/java/**` (35 classes) | missing JDK classes as TeaVM `T`-classes, plus `TCompatParker` (green-thread parking) | JDK API gaps of TeaVM; upstreamable to TeaVM |
| `compat-ext/**.java.add` (3), `**.java.sed` (3) | members appended to TeaVM's own `TRuntime`, `TThread`, `TCollections`; bug fixes in `TFileInputStream`, `TThread`, `TArrayBlockingQueue` | missing methods on classes TeaVM has. Classes earlier on TeaVM's `-p` win (it reads class files in `-p` order), so the extended copies replace the stock ones |
| `deps-patches/src` (4 files) | patched copies of `jnr.posix.JavaFileStat`, `jnr.posix.JavaLibCHelper`, `jnr.constants.ConstantSet`, `org.jcodings.util.ArrayReader` | dependency code JRuby can't fix from its side; they precede the jars on `-p` |
| `gems-src/` | `stringio` 3.2.0 and `strscan` 3.1.8 Java sources (default gems) | their jars in jruby-stdlib have no `$POPULATOR`s; compiling them with JRuby's AnnotationBinder makes them bindable without reflection. `StringIO` drops its MethodHandle compatibility shims |
| `teavm-plugin/` | `NoAssertionsPlugin` (TeaVM compiler plugin, `META-INF/services`) | TeaVM's `desiredAssertionStatus()` is `true`, so JRuby's `assert`s would run in the browser |
| `web/` | REPL page, smoke page, wasm page | |

## Build pipeline (scripts/compile.sh)

1. compat + `compat-ext` (TeaVM source + appended members) -> `build/compat`
2. deps-patches -> `build/deps-patches`
3. JRuby's annotation processor (`org.jruby.anno.AnnotationBinder`, compiled first, as in core/pom.rb)
4. javac of the whole patched tree + `gems-src` with `-processor org.jruby.anno.AnnotationBinder`
   (generates `org/jruby/gen/*$POPULATOR.java` + `annotated_classes.txt`)
5. `InvokerGenerator` writes the 2888 `$INVOKER$` classes. It is pruned from our tree together with its
   ASM-based `DumpingInvocationMethodFactory`, so it runs from the stock `jruby-base` jar placed *after* our
   classes on the classpath (build time only; our patched classes are what it inspects).
6. `scripts/gen-registry.sh` writes `org.jruby.gen.PopulatorRegistryImpl` (switch over 136 populator names,
   minus Java integration, Ripper and Digest) plus its `META-INF/services` entry; then the populators compile.

## TeaVM analysis error rounds (JS target)

| Round | Errors | Distinct | What changed |
|---|---|---|---|
| 0 unmodified tree, minimal embed | 37 | 21 | (`Ruby.newInstance(...).evalScriptlet`) |
| 1 Ruby.java statics + JIT/JMX/embed/FFI/socket/codegen pruned, facades | 37 | 18 | analysis still stopped early |
| 2 compat locks/Semaphore/queues/atomic array/EIIE/Process | 181 | 76 | deeper boot visible |
| 3 static PopulatorRegistry (ServiceLoader) | 276 | 107 | all core methods reachable |
| 4 VarHandle/MethodHandle removal, StaticScope, invalidators, NBHM, IO channels compat, FilenoUtil/ShellLauncher/SelectExecutor facades | 113 | 65 | |
| 5 jnr-posix/jnr-constants deps-patches, Runtime/Thread compat-ext, BuiltinExtensions, uri:classloader -> VFS, many single sites | 22 | 15 | |
| 6 StringIO direct calls, joda `toTimeZone` paths, Watchable, IGV, rbconfig | 2 | 1 | |
| 7 `RubyDateFormatter.formatWeekYear` without GregorianCalendar | **0** | 0 | jruby.js written (64 MB debug) |

wasm-gc afterwards: 1 error (`URLClassLoader` super class of the JRubyClassLoader family must resolve for
wasm's static types) -> `TURLClassLoader` shape-only compat -> 0.

## Runtime fixes (headless Chromium), in the order they appeared

1. `LoggerFactory` builds loggers by reflection -> always `StandardErrorLogger`.
2. `RubyModule.checkAliasFrameAccesses` reads `@JRubyMethod` reflectively -> skipped when metadata is missing.
3. `OutputStrings.getVersionString` does `REVISION.substring(0, 10)` -> generated `Constants.java` carries the full SHA.
4. TeaVM's `Collections.EMPTY_MAP.clear()` throws (JDK: no-op) -> `RubyClass.addInvalidatorsAndFlush` skips empty caches.
5. **Booted**: `puts 1 + 1` -> `2`.
6. jcodings tables (`/tables/*.bin`, `getResourceAsStream`) -> patched `ArrayReader` falls back to
   `${jcodings.tables.dir}`; the tables ship inside `stdlib.zip` (`/jruby/jcodings/tables`).
7. `Sprintf` float formatting used `NumberFormat`, which in TeaVM loses the integer digits for `Locale.US`
   (`1.5` printed as `0.0`) -> `Double.toString` feeds the same digit scanner.
8. Blocking code (Fiber, `Enumerator#next`, `Thread#value`) needs a TeaVM thread: `rubyEvalAsync` runs the
   eval on a `java.lang.Thread` (TeaVM green thread) and calls back with the JSON result.
9. `-O 2` (ADVANCED) miscompiles some paths ("Cannot read properties of undefined (reading 'cIP')" in
   `String#upcase` with non-ASCII and in ERB). The production build uses the default SIMPLE level + `-m`.
10. wasm-gc: `Helpers.errnoFromException` rethrow-and-multi-catch produced invalid `br_on_cast` -> instanceof chain.
11. wasm-gc: the loader's `createWeakRef` does `new WeakRef(null)` for `new WeakReference(null)` -> the copied
    loader returns an empty ref for null (sed in build.sh).
12. joda-time: no tz database resources. `DateTimeZone.setProvider` needs `SecurityManager.checkPermission`
    (missing), so instead the compiled tz database from the joda jar ships in `stdlib.zip` and
    `org.joda.time.DateTimeZone.Folder` points at it; `user.timezone` is the browser's zone (`Intl`).
13. TeaVM bug: `FileInputStream.read()` sign-extends (`buffer[0]` instead of `buffer[0] & 0xFF`), so
    `DataInputStream` hit EOF on any byte >= 0x80 (joda zone files) -> `compat-ext/.../TFileInputStream.java.sed`.

14. Threads, round 2. Ruby's main thread is now one long-lived TeaVM thread ("ruby-main") that takes eval
    requests from a queue, so `Thread.main == Thread.current` and thread locals persist between evals. Locks,
    conditions and semaphores really block (parking in `TCompatParker`), which made `Queue#pop`, `Mutex`
    held across `sleep`, `ConditionVariable` and `Thread#wakeup` work. Finding the causes took several TeaVM
    0.16.0 bugs and pitfalls:
    * `ArrayBlockingQueue`'s wait handler resumes a thread without restoring `Thread.currentThread()`. It
      resumes an interrupted waiter synchronously on the interrupter's stack, and it clears the interrupt
      handler of the wrong thread. Fixed in `compat-ext/.../TArrayBlockingQueue.java.sed`.
    * `Thread.sleep` resumes after an interrupt with the wrong current thread. On the JS backend,
      `Thread.start()` leaves `currentThread` pointing at the new thread in the starter. Both are fixed in
      `TThread.java.sed`.
    * `Object.wait()` does not re-acquire the monitor when interrupted, so the next monitor exit throws
      IllegalMonitorStateException. The compat locks therefore avoid `Object.wait` altogether.
    * A compat helper class that references `TThread` must itself be named `T...`. A plain class
      (`CompatParker`) is not run through TeaVM's classlib renaming and gets its own unrelated copy of
      `TThread`, with a separate `currentThread`.
    * `Semaphore.tryAcquire(Long.MAX_VALUE, ms)`, which JRuby uses for `sleep` without a timeout, overflowed
      the deadline.
15. Assertions: `teavm-plugin/NoAssertionsPlugin` installs TeaVM's own `AssertionRemoval` transformer. One JRuby
    assert (`Thread.currentThread() == getNativeThread()`) had fired.

## JRuby source changes, by area (all marked `// TEAVM:`)

**Runtime class generation / JIT (pruned)**: `compiler/*` except small interfaces (`JITCompiler` is an inert
facade: methods always stay interpreted), `ir/targets/**`, `ir/Compiler`, `java/codegen/*` except `Reified`,
`anno/IndyBinder`, `anno/InvokerGenerator`, `InvocationMethodFactory`, `DumpingInvocationMethodFactory`,
`InvokeDynamicMethodFactory`, `DynamicScopeGenerator`, `MathLinker`, SwitchPoint invalidators.
`RubyClass.reify` is a no-op; `RubyObjectSpecializer` returns the plain allocator; `MethodFactory.createFactory`
throws; `IRClosure`/`IRRuntimeHelpers` always create interpreted bodies; `Ruby.tryCompile`/`runNormally`
bytecode paths removed; `CompiledScriptLoader` raises.

**java.lang.invoke**: VarHandle fields in `Ruby`, `RubyModule` (via `scripts/varhandle.py`), `RubyHashLinkedBuckets`,
`VariableAccessor`/`AtomicVariableTable`/`VariableTableManager` (plain fields + `casStamp`), `StringSupport`/
`SipHashInline` (`readLongLE` byte loop instead of `byteArrayViewVarHandle`), `NonBlockingHashMapLong`
(HashMap-backed, same API), `TraceEventManager` (no MutableCallSite), `BlockBody`/`RubyModule` id-test handles,
`Helpers.LOOKUP`, `RubyProcess` NativeThread handles, `ManyVarsDynamicScope.CONSTRUCTOR`,
`StaticScope.construct` = `new ManyVarsDynamicScope(this, parent)`, `OptoFactory` (no MethodHandle constants,
`ObjectIdentityInvalidator`/`GenerationInvalidator`), `ConstantInvalidator` extends `ObjectIdentityInvalidator`.

**Ruby constructor**: no JRubyClassLoader, JMX beans, ThreadPoolExecutors (an `Executor` that starts a new
green thread), SecurityHelper, bundler, subspawn; `POSIXFactory.getJavaPOSIX`; Prism off in `ParserManager`;
`initJavaSupport` loads only `JRubyUtilLibrary`.

**Reflection by name**: `RubyModule.loadPopulatorFor` -> `PopulatorRegistry` (ServiceLoader, resolved by TeaVM
at compile time); `BuiltinExtensions` table for `JRuby::Util.load_ext`/`LoadService.reflectedLoad`
(jruby, rbconfig, date, coverage, zlib, etc, fcntl, cgi/escape, pathname, bigdecimal, monitor, io/nonblock,
stringio, strscan); `ClassExtensionLibrary.tryFind` returns null; `CompilerPass.createPassInstance` switch;
`@JRubyConstant` fields of `RubyEncoding`, `RubyConverter`, `RubyIOBuffer`, `RubyBigDecimal` become generated
`defineJRubyConstants` methods (`scripts/gen-constants.py`); `LoggerFactory`; `RubySignal` facade;
`EncodingService` console charset; `SeekableByteChannelImpl` reflective fields off; `Java.trySetAccessible` false.

**Java integration**: `Java.getProxyClass` raises NotImplementedError, `Java.getInstance` maps raw Java objects
to nil, block-to-interface and Ruby-subclasses-of-Java raise; Java populators are not registered.

**IO**: `RandomAccessFileChannel` (new: FileChannel over RandomAccessFile) replaces `getChannel()` /
`Files.newByteChannel(file.toPath())` in `RegularFileResource`, `NullDeviceResource`; `LoadServiceResource`
and `Parser` read through streams; `RubyGlobal.initSTDIO` always wraps the configured Java streams;
`ChannelFD.nativeDeviceChannel` raises (no jnr-enxio devices); `FilenoUtil` facade (fake filenos only);
`SelectExecutor` facade (everything is ready); `SelectorFactory`, `PosixShim.pipe`, `IO::Buffer.map` raise;
`ShellLauncher` facade + `Helpers.execWithoutReturn` raise (no processes); `ClasspathLauncher` facade.

**Resources**: `uri:classloader:` maps onto `${jruby.classloader.root}` (`URLResource`, `LoadService.getClassPathResource`),
so JRuby's kernel `.rb` files (`core/src/main/ruby`) are plain files in TeaVM's VFS (`/jruby/classpath`). This
needed 3 small patches instead of a TeaVM ResourceSupplier plugin plus URL emulation.

**Backtraces**: `NoStackWalker` (empty Java stack) + `BacktraceData` builds Ruby backtraces from JRuby's own
frame stack when no Java frames exist.

**Misc**: `Math.multiplyHigh` inlined in `RubyFixnum`; `System.getenv()` -> empty environment; `RubyGC`/`RubyProcess.times`
without `java.lang.management`; `RubyTime`/`RubyDate` without `java.sql`, `Calendar` conversions and
`TimeZone`; `RubyDateFormatter.formatWeekYear` computed directly; `RubyEtc.uname` nodename `localhost`;
`ModeFlags.NOSHARE_DELETE` null; `OpenFile.rbW32WriteConsole` uses System.out; `JarFileResource` times null;
`RegularFileResource.canExecute`/`isSymLink` false; `RubyFileTest.identical?` via canonical paths;
`Helpers.exit` hard exit -> `MainExitException`.

## compat (TeaVM JDK gaps)

`java.lang`: ExceptionInInitializerError, Process, ThreadGroup, UnsatisfiedLinkError, IllegalThreadStateException,
ClassFormatError, UnsupportedClassVersionError; `Runtime.exec*` (throws IOException), `addShutdownHook`,
`maxMemory`, `halt`; `Thread.State`, `getState`, `threadId`, `setContextClassLoader`, `getThreadGroup`, `dumpStack`.
`java.util.concurrent`: locks.{Lock, ReadWriteLock, Condition, ReentrantLock, ReentrantReadWriteLock}. They
track an owner and a hold count with no atomics, because green threads only switch at suspension points.
Contended `lock()`, `Condition.await` and `Semaphore.acquire` park in `java.lang.TCompatParker` (FIFO,
timeouts, interrupt-safe), plus Semaphore, ConcurrentLinkedQueue,
CopyOnWriteArraySet, atomic.AtomicReferenceArray; `Collections.unmodifiableSortedSet`.
`java.nio.channels`: Channels (stream adapters), FileChannel/FileLock/MapMode (abstract), SelectableChannel,
Selector, SelectionKey, SocketChannel, spi.{AbstractInterruptibleChannel, AbstractSelectableChannel,
SelectorProvider}, Interruptible/Gathering/ScatteringByteChannel, a few exceptions. `java.io.FileDescriptor`,
`java.net.URLClassLoader` (shape only).

## deps-patches

* `jnr.posix.JavaFileStat`: java.io.File attributes only (no PosixFileAttributes/DosFileAttributes/toPath).
* `jnr.posix.JavaLibCHelper.getpid`: 1 (no ProcessHandle/ManagementFactory).
* `jnr.constants.ConstantSet`: static switch over the Linux constant enums (no getResource/Class.forName).
* `org.jcodings.util.ArrayReader`: tables from `${jcodings.tables.dir}` when not a resource.

## Known gaps

* No Java integration (`java_import`, proxies), no subprocesses, sockets, FFI, `IO.pipe`, `IO.select` on real fds,
  signals, `ObjectSpace.each_object` (disabled), Digest/OpenSSL/JSON/Psych/Ripper (Java exts not registered or excluded).
* Ruby threads are TeaVM green threads (cooperative). A busy loop in one thread starves the others until it
  blocks or sleeps.
* Code that blocks must run through `rubyEvalAsync` (the REPL and tests do it). `rubyEval` is synchronous.
* wasm-gc boots and passes all 29 non-blocking test cases through the synchronous API. Any suspension of a
  JRuby thread (Fiber, `Enumerator#next`, Queue, sleep, and the async eval worker itself) crashes TeaVM
  0.16.0's wasm coroutine runtime with `Maximum call stack size exceeded` in
  `org.teavm.runtime.Fiber.reversePush`.
* Backtraces have file:line but every frame is labelled like a method (no `<class:...>`/`block in`), because the
  Java frames that carry that information do not exist.
