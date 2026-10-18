package android.util;

import org.chunkybacon.sim.Device;

/** android.util.Log (stand-in): lines for the simulated phone's logcat. */
public final class Log {
    public static final int VERBOSE = 2, DEBUG = 3, INFO = 4, WARN = 5, ERROR = 6, ASSERT = 7;

    private Log() {}

    private static int out(String level, String tag, String msg, Throwable tr) {
        Device.log(level, tag, tr == null ? msg : msg + "\n" + tr);
        return 1;
    }
    public static int v(String tag, String msg) { return out("V", tag, msg, null); }
    public static int d(String tag, String msg) { return out("D", tag, msg, null); }
    public static int i(String tag, String msg) { return out("I", tag, msg, null); }
    public static int w(String tag, String msg) { return out("W", tag, msg, null); }
    public static int e(String tag, String msg) { return out("E", tag, msg, null); }
    public static int e(String tag, String msg, Throwable tr) { return out("E", tag, msg, tr); }
    public static int wtf(String tag, String msg) { return out("A", tag, msg, null); }
}
