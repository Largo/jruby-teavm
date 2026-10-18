package android.content.res;

import org.chunkybacon.sim.Device;

/** android.content.res.Configuration (stand-in): the orientation, live from the simulated phone. */
public class Configuration {
    public static final int ORIENTATION_PORTRAIT = 1;
    public static final int ORIENTATION_LANDSCAPE = 2;
    public int orientation = ORIENTATION_PORTRAIT;
    public int getOrientation() { orientation = Device.getOrientation(); return orientation; }
}
