package android.widget;

import android.content.Context;
import android.view.ViewGroup;
import org.chunkybacon.sim.Json;

/** android.widget.LinearLayout (stand-in): children in a row or a column. */
public class LinearLayout extends ViewGroup {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    private int orientation = HORIZONTAL;
    private int gravity = android.view.Gravity.START | android.view.Gravity.TOP;

    public LinearLayout(Context context) { super(context); }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public float weight;
        public int gravity = -1;

        public LayoutParams(int width, int height) { super(width, height); }
        public LayoutParams(int width, int height, float weight) { super(width, height); this.weight = weight; }
        public LayoutParams(ViewGroup.LayoutParams source) { super(source); }

        @Override public void describe(Json j) {
            super.describe(j);
            if (weight != 0) j.put("weight", (double) weight);
            if (gravity != -1) j.put("gravity", gravity);
        }
    }

    public int getOrientation() { return orientation; }
    public void setOrientation(int orientation) { this.orientation = orientation; }
    public int getGravity() { return gravity; }
    public void setGravity(int gravity) { this.gravity = gravity; }

    @Override protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return orientation == VERTICAL
            ? new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override public void describe(Json j) {
        super.describe(j);
        j.put("orientation", orientation == VERTICAL ? "vertical" : "horizontal").put("gravity", gravity);
    }

    @Override protected String kind() { return "LinearLayout"; }
}
