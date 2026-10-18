package android.widget;

import android.content.Context;
import android.view.ViewGroup;
import org.chunkybacon.sim.Json;

/** android.widget.FrameLayout (stand-in): children on top of each other. */
public class FrameLayout extends ViewGroup {
    public FrameLayout(Context context) { super(context); }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public int gravity = -1;
        public LayoutParams(int width, int height) { super(width, height); }
        public LayoutParams(int width, int height, int gravity) { super(width, height); this.gravity = gravity; }
        public LayoutParams(ViewGroup.LayoutParams source) { super(source); }

        @Override public void describe(Json j) {
            super.describe(j);
            if (gravity != -1) j.put("gravity", gravity);
        }
    }

    @Override protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    @Override protected String kind() { return "FrameLayout"; }
}
