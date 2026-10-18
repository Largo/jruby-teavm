package android.os;

/** android.os.Build (stand-in): the simulated phone runs Android 14 (API 34), the lowest Ruboto 2 runs on. */
public class Build {
    public static final String MODEL = "Chunky Phone (simulated)";
    public static final String MANUFACTURER = "chunkybacon";

    public static class VERSION {
        public static final int SDK_INT = 34;
        public static final String RELEASE = "14";
    }

    public static class VERSION_CODES {
        public static final int TIRAMISU = 33;
        public static final int UPSIDE_DOWN_CAKE = 34;
    }
}
