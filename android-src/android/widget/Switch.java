package android.widget;

import android.content.Context;

/** android.widget.Switch (stand-in). */
public class Switch extends CompoundButton {
    public Switch(Context context) { super(context); }
    @Override protected String kind() { return "Switch"; }
}
