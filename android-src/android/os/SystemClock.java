package android.os;

import org.chunkybacon.sim.Device;

/** android.os.SystemClock (stand-in): the simulated phone's clock. */
public class SystemClock {
    public static long uptimeMillis() { return Device.now(); }
    public static long elapsedRealtime() { return Device.now(); }
}
