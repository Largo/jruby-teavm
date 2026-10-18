package android.view;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import org.chunkybacon.sim.Json;

/** android.view.ViewGroup (stand-in): a view with children. */
public abstract class ViewGroup extends View implements ViewParent {
    private final List<View> children = new ArrayList<>();

    public ViewGroup(Context context) { super(context); }

    public static class LayoutParams {
        public static final int FILL_PARENT = -1;
        public static final int MATCH_PARENT = -1;
        public static final int WRAP_CONTENT = -2;

        public int width;
        public int height;

        public LayoutParams(int width, int height) { this.width = width; this.height = height; }
        public LayoutParams(LayoutParams source) { this(source.width, source.height); }

        public void describe(Json j) { j.put("width", width).put("height", height); }
    }

    public static class MarginLayoutParams extends LayoutParams {
        public int leftMargin, topMargin, rightMargin, bottomMargin;

        public MarginLayoutParams(int width, int height) { super(width, height); }
        public MarginLayoutParams(LayoutParams source) { super(source); }

        public void setMargins(int left, int top, int right, int bottom) {
            leftMargin = left; topMargin = top; rightMargin = right; bottomMargin = bottom;
        }

        @Override public void describe(Json j) {
            super.describe(j);
            if (leftMargin != 0 || topMargin != 0 || rightMargin != 0 || bottomMargin != 0) {
                j.key("margins").open('[').value(leftMargin).value(topMargin).value(rightMargin).value(bottomMargin).close(']');
            }
        }
    }

    protected LayoutParams generateDefaultLayoutParams() {
        return new MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }

    public void addView(View child) { addView(child, -1); }

    public void addView(View child, int index) {
        if (child.parent != null) {
            throw new IllegalStateException("The specified child already has a parent. You must call removeView() on the child's parent first.");
        }
        if (child.getLayoutParams() == null) child.setLayoutParams(generateDefaultLayoutParams());
        if (index < 0 || index > children.size()) children.add(child); else children.add(index, child);
        child.parent = this;
    }

    public void addView(View child, LayoutParams params) {
        child.setLayoutParams(params);
        addView(child, -1);
    }

    public void removeView(View child) { if (children.remove(child)) child.parent = null; }
    public void removeViewAt(int index) { removeView(children.get(index)); }
    public void removeAllViews() { for (View c : children) c.parent = null; children.clear(); }
    public int getChildCount() { return children.size(); }
    public View getChildAt(int index) { return index >= 0 && index < children.size() ? children.get(index) : null; }
    public int indexOfChild(View child) { return children.indexOf(child); }

    @Override public View findViewById(int id) {
        View self = super.findViewById(id);
        if (self != null) return self;
        for (View c : children) {
            View found = c.findViewById(id);
            if (found != null) return found;
        }
        return null;
    }

    @Override public void describe(Json j) {
        super.describe(j);
        j.key("children").open('[');
        for (View c : children) { j.item().open('{'); c.describe(j); j.close('}'); }
        j.close(']');
    }

    @Override protected String kind() { return "ViewGroup"; }
}
