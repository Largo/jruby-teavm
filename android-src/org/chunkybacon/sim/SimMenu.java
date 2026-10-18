package org.chunkybacon.sim;

import android.view.Menu;
import android.view.MenuItem;
import java.util.ArrayList;
import java.util.List;

/** The options menu of the simulated phone's app bar. */
public final class SimMenu implements Menu {
    final List<Item> items = new ArrayList<>();
    private int nextId = 0x7f0a1000;

    public MenuItem add(CharSequence title) { return add(0, nextId++, 0, title); }

    public MenuItem add(int groupId, int itemId, int order, CharSequence title) {
        Item item = new Item(itemId, order, title);
        int at = items.size();
        while (at > 0 && items.get(at - 1).order > order) at--;
        items.add(at, item);
        return item;
    }

    public MenuItem findItem(int id) { for (Item i : items) if (i.id == id) return i; return null; }
    public MenuItem getItem(int index) { return items.get(index); }
    public int size() { return items.size(); }
    public void clear() { items.clear(); }
    public void removeItem(int id) { items.removeIf(i -> i.id == id); }

    /** true when the item's own listener handled the click */
    public static boolean clickListener(MenuItem item) {
        Item i = (Item) item;
        return i.listener != null && i.listener.onMenuItemClick(item);
    }

    void describe(Json j) {
        j.open('[');
        for (int n = 0; n < items.size(); n++) {
            Item i = items.get(n);
            if (!i.visible) continue;
            j.item().open('{').put("index", n).put("title", String.valueOf(i.title)).put("action", i.show != 0);
            if (!i.enabled) j.put("enabled", false);
            if (i.checkable) j.put("checked", i.checked);
            j.close('}');
        }
        j.close(']');
    }

    public static final class Item implements MenuItem {
        final int id;
        final int order;
        CharSequence title;
        OnMenuItemClickListener listener;
        int show = SHOW_AS_ACTION_NEVER;
        boolean enabled = true, visible = true, checkable = false, checked = false;

        Item(int id, int order, CharSequence title) { this.id = id; this.order = order; this.title = title; }

        public int getItemId() { return id; }
        public CharSequence getTitle() { return title; }
        public MenuItem setTitle(CharSequence title) { this.title = title; return this; }
        public MenuItem setOnMenuItemClickListener(OnMenuItemClickListener l) { listener = l; return this; }
        public void setShowAsAction(int actionEnum) { show = actionEnum; }
        public MenuItem setEnabled(boolean e) { enabled = e; return this; }
        public boolean isEnabled() { return enabled; }
        public MenuItem setVisible(boolean v) { visible = v; return this; }
        public boolean isVisible() { return visible; }
        public MenuItem setCheckable(boolean c) { checkable = c; return this; }
        public MenuItem setChecked(boolean c) { checked = c; return this; }
        public boolean isChecked() { return checked; }
        public MenuItem setIcon(int iconRes) { return this; }
        @Override public String toString() { return String.valueOf(title); }
    }
}
