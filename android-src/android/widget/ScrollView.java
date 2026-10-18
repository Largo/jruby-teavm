package android.widget;

import android.content.Context;
import android.view.View;

/** android.widget.ScrollView (stand-in): one child, scrolled by the page. */
public class ScrollView extends FrameLayout {
    public ScrollView(Context context) { super(context); }

    @Override public void addView(View child, int index) {
        if (getChildCount() > 0) throw new IllegalStateException("ScrollView can host only one direct child");
        super.addView(child, index);
    }

    @Override protected String kind() { return "ScrollView"; }
}
