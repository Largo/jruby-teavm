package android.widget;

import android.content.Context;
import org.chunkybacon.sim.Device;

/** android.widget.Toast (stand-in): the page's phone shows it for 2 s (LENGTH_SHORT) or 3.5 s. */
public class Toast {
    public static final int LENGTH_SHORT = 0;
    public static final int LENGTH_LONG = 1;

    private CharSequence text;
    private int duration;

    public Toast(Context context) {}

    public static Toast makeText(Context context, CharSequence text, int duration) {
        Toast t = new Toast(context);
        t.text = text;
        t.duration = duration;
        return t;
    }

    public void show() { Device.toast(this); }
    public void cancel() {}
    public void setText(CharSequence text) { this.text = text; }
    public CharSequence getText() { return text; }
    public void setDuration(int duration) { this.duration = duration; }
    public int getDuration() { return duration; }
}
