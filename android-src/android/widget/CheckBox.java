package android.widget;

import android.content.Context;

/** android.widget.CheckBox (stand-in). */
public class CheckBox extends CompoundButton {
    public CheckBox(Context context) { super(context); }
    @Override protected String kind() { return "CheckBox"; }
}
