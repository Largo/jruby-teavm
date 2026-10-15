package jrubyweb;

import org.jruby.Ruby;
import org.jruby.RubyInstanceConfig;

public class Main {
    public static void main(String[] args) {
        System.setProperty("jruby.compile.mode", "OFF");
        System.setProperty("jruby.native.enabled", "false");
        System.setProperty("jruby.compile.invokedynamic", "false");
        System.setProperty("jruby.jit.threshold", "-1");
        System.setProperty("jruby.parser.prism", "false");
        System.setProperty("os.name", "Linux");
        System.setProperty("os.arch", "x86_64");
        System.setProperty("java.vm.name", "TeaVM");
        System.setProperty("jruby.home", "/jruby");
        System.setProperty("user.dir", "/home");
        RubyInstanceConfig config = new RubyInstanceConfig();
        config.setCompileMode(RubyInstanceConfig.CompileMode.OFF);
        config.setNativeEnabled(false);
        config.setDisableGems(true);
        config.setJitThreshold(-1);
        Ruby runtime = Ruby.newInstance(config);
        runtime.evalScriptlet("puts 1+1");
    }
}
