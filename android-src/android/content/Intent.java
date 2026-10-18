package android.content;

import android.os.Bundle;

/** android.content.Intent (stand-in): what activity to start, and its extras. */
public class Intent {
    public static final int FLAG_ACTIVITY_NEW_TASK = 0x10000000;
    public static final int FLAG_ACTIVITY_CLEAR_TOP = 0x04000000;
    public static final String ACTION_MAIN = "android.intent.action.MAIN";

    private final Bundle extras = new Bundle();
    private Class<?> target;
    private int flags;
    private String action;

    public Intent() {}
    public Intent(String action) { this.action = action; }
    public Intent(Context context, Class<?> cls) { this.target = cls; }

    public Intent setClass(Context context, Class<?> cls) { this.target = cls; return this; }
    public Class<?> getTargetClass() { return target; }
    public String getAction() { return action; }
    public Intent setAction(String action) { this.action = action; return this; }
    public Intent addFlags(int f) { flags |= f; return this; }
    public Intent setFlags(int f) { flags = f; return this; }
    public int getFlags() { return flags; }

    public Intent putExtra(String name, String value) { extras.putString(name, value); return this; }
    public Intent putExtra(String name, int value) { extras.putInt(name, value); return this; }
    public Intent putExtra(String name, long value) { extras.putLong(name, value); return this; }
    public Intent putExtra(String name, double value) { extras.putDouble(name, value); return this; }
    public Intent putExtra(String name, boolean value) { extras.putBoolean(name, value); return this; }
    public Intent putExtras(Bundle b) { extras.putAll(b); return this; }

    public boolean hasExtra(String name) { return extras.containsKey(name); }
    public String getStringExtra(String name) { return extras.getString(name); }
    public int getIntExtra(String name, int def) { return extras.getInt(name, def); }
    public long getLongExtra(String name, long def) { return extras.getLong(name, def); }
    public double getDoubleExtra(String name, double def) { return extras.getDouble(name, def); }
    public boolean getBooleanExtra(String name, boolean def) { return extras.getBoolean(name, def); }
    public Bundle getExtras() { return extras; }
    public Bundle getBundleExtra(String name) { return null; }

    @Override public String toString() {
        return "Intent { " + (target != null ? "cmp=" + target.getName() + " " : "") + extras + " }";
    }
}
