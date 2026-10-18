package android.view;

/** android.view.MenuItem (stand-in): org.chunkybacon.sim.SimMenu.Item implements it. */
public interface MenuItem {
    int SHOW_AS_ACTION_NEVER = 0;
    int SHOW_AS_ACTION_IF_ROOM = 1;
    int SHOW_AS_ACTION_ALWAYS = 2;
    int SHOW_AS_ACTION_WITH_TEXT = 4;

    int getItemId();
    CharSequence getTitle();
    MenuItem setTitle(CharSequence title);
    MenuItem setOnMenuItemClickListener(OnMenuItemClickListener listener);
    void setShowAsAction(int actionEnum);
    MenuItem setEnabled(boolean enabled);
    boolean isEnabled();
    MenuItem setVisible(boolean visible);
    boolean isVisible();
    MenuItem setCheckable(boolean checkable);
    MenuItem setChecked(boolean checked);
    boolean isChecked();
    MenuItem setIcon(int iconRes);

    interface OnMenuItemClickListener {
        boolean onMenuItemClick(MenuItem item);
    }
}
