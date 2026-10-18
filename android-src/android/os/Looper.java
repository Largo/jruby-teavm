package android.os;

/** android.os.Looper (stand-in): the simulated phone has only the main thread's. */
public class Looper {
    private static final Looper MAIN = new Looper();
    public static Looper getMainLooper() { return MAIN; }
    public static Looper myLooper() { return MAIN; }
}
