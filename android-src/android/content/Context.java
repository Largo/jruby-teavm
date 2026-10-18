package android.content;

import android.content.res.Resources;
import org.chunkybacon.sim.Device;

/** android.content.Context (stand-in, chunkybacon Ruboto lesson). */
public abstract class Context {
    public static final int MODE_PRIVATE = 0;

    public void startActivity(Intent intent) { Device.startActivity(intent); }
    public String getPackageName() { return "org.ruboto.example"; }
    public Context getApplicationContext() { return this; }
    public Resources getResources() { return Resources.INSTANCE; }
    public SharedPreferences getSharedPreferences(String name, int mode) { return Device.preferences(name); }
}
