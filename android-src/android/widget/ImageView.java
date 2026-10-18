package android.widget;

import android.content.Context;
import android.view.View;
import org.chunkybacon.sim.Drawables;
import org.chunkybacon.sim.Json;

/** android.widget.ImageView (stand-in): shows one of the app's drawables (R.drawable.*). */
public class ImageView extends View {
    public enum ScaleType { CENTER, CENTER_CROP, CENTER_INSIDE, FIT_CENTER, FIT_END, FIT_START, FIT_XY, MATRIX }

    private int resource = 0;
    private ScaleType scaleType = ScaleType.FIT_CENTER;
    private boolean adjustViewBounds = false;

    public ImageView(Context context) { super(context); }

    public void setImageResource(int resId) {
        if (resId != 0 && Drawables.name(resId) == null) {
            throw new IllegalArgumentException("Resource ID #0x" + Integer.toHexString(resId) + " is not a drawable of this app");
        }
        resource = resId;
    }
    public int getImageResource() { return resource; }
    public void setScaleType(ScaleType type) { scaleType = type; }
    public ScaleType getScaleType() { return scaleType; }
    public void setAdjustViewBounds(boolean adjust) { adjustViewBounds = adjust; }
    public void setContentDescription(CharSequence text) {}

    @Override public void describe(Json j) {
        super.describe(j);
        if (resource != 0) j.put("drawable", Drawables.name(resource));
        j.put("scaleType", scaleType.name());
    }

    @Override protected String kind() { return "ImageView"; }
}
