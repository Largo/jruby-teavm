package android.widget;

import android.content.Context;
import android.view.Gravity;

/** android.widget.Button (stand-in). */
public class Button extends TextView {
    public Button(Context context) { super(context); setGravity(Gravity.CENTER); }
    @Override protected String kind() { return "Button"; }
}
