package android.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import org.chunkybacon.sim.Device;
import org.chunkybacon.sim.Json;
import org.chunkybacon.sim.SimMenu;

/**
 * android.app.Activity (stand-in, chunkybacon Ruboto lesson). The lifecycle
 * methods do what Activity's do for an app that does not override them;
 * the simulated phone (ruboto_sim.rb) calls them in Android's order.
 */
public class Activity extends ContextThemeWrapper {
    public static final int RESULT_OK = -1;
    public static final int RESULT_CANCELED = 0;

    private CharSequence title = null;
    private View content;
    private Intent intent = new Intent();
    private boolean finishing = false;
    private String state = "new";
    private SimMenu menu = null;
    private boolean menuDirty = true;
    private boolean superCalled = false;

    public Activity() {}

    private void lifecycle(String s) { state = s; superCalled = true; }

    public void onCreate(Bundle savedInstanceState) { lifecycle("created"); }
    public void onStart() { lifecycle("started"); }
    public void onRestart() { superCalled = true; }
    public void onResume() { lifecycle("resumed"); }
    public void onPause() { lifecycle("paused"); }
    public void onStop() { lifecycle("stopped"); }
    public void onDestroy() { lifecycle("destroyed"); }
    public void onSaveInstanceState(Bundle outState) { superCalled = true; }
    public void onRestoreInstanceState(Bundle savedInstanceState) { superCalled = true; }
    public void onBackPressed() { finish(); }
    public boolean onCreateOptionsMenu(Menu menu) { return true; }
    public boolean onPrepareOptionsMenu(Menu menu) { return true; }
    public boolean onOptionsItemSelected(MenuItem item) { return false; }

    /** Android throws SuperNotCalledException when an override of onCreate (and friends) does not call super */
    public boolean simTakeSuperCalled() { boolean called = superCalled; superCalled = false; return called; }
    public String simState() { return state; }
    public void simState(String s) { state = s; }

    public void setContentView(View view) {
        if (view.getLayoutParams() == null) {
            view.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        content = view;
    }
    public void setContentView(int layoutResID) {
        throw new UnsupportedOperationException("XML layouts (res/layout) are not part of the simulated phone: build the views in Ruby");
    }
    public View simContentView() { return content; }
    public View findViewById(int id) { return content == null ? null : content.findViewById(id); }

    public void setTitle(CharSequence title) { this.title = title; }
    public CharSequence getTitle() { return title; }

    public Intent getIntent() { return intent; }
    public void setIntent(Intent intent) { this.intent = intent; }

    public void finish() { finishing = true; Device.finish(this); }
    public boolean isFinishing() { return finishing; }
    public boolean isDestroyed() { return "destroyed".equals(state); }

    public void runOnUiThread(Runnable action) { action.run(); }
    public SharedPreferences getPreferences(int mode) { return getSharedPreferences(getLocalClassName(), mode); }
    public String getLocalClassName() { return getClass().getSimpleName(); }

    public void invalidateOptionsMenu() { menuDirty = true; }
    public boolean simMenuDirty() { return menuDirty; }
    public Menu simNewMenu() { menu = new SimMenu(); menuDirty = false; return menu; }
    public Menu simMenu() { return menu; }

    public void describe(Json j) {
        j.put("title", title == null ? null : title.toString()).put("state", state);
        j.put("dialogTheme", getThemeResId() == android.R.style.Theme_Dialog);
        if (menu != null && menu.size() > 0) { j.key("menu"); org.chunkybacon.sim.Device.describeMenu(menu, j); }
        if (content != null) { j.key("content").open('{'); content.describe(j); j.close('}'); }
    }
}
