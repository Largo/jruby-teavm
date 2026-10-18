package android.view;

/** android.view.Menu (stand-in): org.chunkybacon.sim.SimMenu implements it. */
public interface Menu {
    int NONE = 0;
    int FIRST = 1;

    MenuItem add(CharSequence title);
    MenuItem add(int groupId, int itemId, int order, CharSequence title);
    MenuItem findItem(int id);
    MenuItem getItem(int index);
    int size();
    void clear();
    void removeItem(int id);
}
