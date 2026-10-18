package android.view;

import android.content.ContextWrapper;

/** android.view.ContextThemeWrapper (stand-in). */
public class ContextThemeWrapper extends ContextWrapper {
    private int theme;
    public void setTheme(int resid) { theme = resid; }
    public int getThemeResId() { return theme; }
}
