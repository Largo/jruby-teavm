package android.os;

import org.chunkybacon.sim.Device;

/** android.os.Handler (stand-in): Runnables on the simulated phone's clock. */
public class Handler {
    public Handler() {}
    public Handler(Looper looper) {}

    public boolean post(Runnable r) { Device.post(r, 0, this); return true; }
    public boolean postDelayed(Runnable r, long delayMillis) { Device.post(r, delayMillis, this); return true; }
    public void removeCallbacks(Runnable r) { Device.cancel(r, this); }
    public void removeCallbacksAndMessages(Object token) { Device.cancel(null, this); }
    public Looper getLooper() { return Looper.getMainLooper(); }
}
