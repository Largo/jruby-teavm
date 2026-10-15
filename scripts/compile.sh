#!/bin/bash
# compile.sh: javac the (patched) JRuby core + launcher with JRuby's own annotation processor,
# then compile the generated $POPULATOR sources and run InvokerGenerator to emit $INVOKER$ classes.
# Output: build/classes (everything TeaVM needs from JRuby itself).
set -eu
here=$(cd "$(dirname "$0")/.." && pwd); cd "$here"
CP=$(ls "$here"/lib/compile/*.jar "$here"/lib/runtime/*.jar 2>/dev/null | tr '\n' :)
STOCK_BASE=/root/workspace/jruby-teavm/shared/jars/jruby-base-deps/jruby-base-10.1.2.0.jar
JFLAGS="-J-Xmx4g -nowarn -encoding UTF-8 --release 21 -XDignore.symbol.file -Xmaxerrs 2000"
rm -rf build/anno build/classes build/work && mkdir -p build/gen-s build/anno build/classes build/work/target/generated-sources/org/jruby/gen
echo "[1/4] annotation processor"
javac $JFLAGS -proc:none -cp "$CP" -sourcepath src -implicit:class -d build/anno \
  src/org/jruby/anno/{FrameField,AnnotationBinder,JRubyMethod}.java src/org/jruby/runtime/Visibility.java \
  src/org/jruby/util/{CodegenUtils,SafePropertyAccessor}.java
echo "[2/4] core + launcher (with AnnotationBinder)"
find "$here/src" -name '*.java' > build/work/sources.txt
( cd build/work && javac $JFLAGS -cp "$here/build/anno:$CP" -processorpath "$here/build/anno:$CP" \
    -processor org.jruby.anno.AnnotationBinder -s "$here/build/gen-s" -implicit:none -d "$here/build/classes" @sources.txt ) \
  > build/javac.log 2>&1 || { grep -E 'error:' -A2 build/javac.log | head -150; grep -c 'error:' build/javac.log; exit 1; }
echo "[3/4] invokers"
cp build/work/target/generated-sources/annotated_classes.txt build/annotated_classes.txt
# InvokerGenerator (+ its ASM-based DumpingInvocationMethodFactory) is pruned from the browser tree, so the
# build-time generator runs from the stock jruby-base jar, AFTER our patched classes on the classpath.
java -Xmx2g -Djruby.bytecode.version=21 -cp "build/classes:$CP:$STOCK_BASE" org.jruby.anno.InvokerGenerator build/annotated_classes.txt build/classes
echo "[4/4] populators: $(ls build/work/target/generated-sources/org/jruby/gen | wc -l)"
javac $JFLAGS -proc:none -cp "build/classes:$CP" -d build/classes build/work/target/generated-sources/org/jruby/gen/*.java
echo "invokers: $(find build/classes -name '*\$INVOKER\$*' | wc -l)  populators: $(ls build/classes/org/jruby/gen | wc -l)"
