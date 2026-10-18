package android.widget;

/** android.widget.Adapter (stand-in). */
public interface Adapter {
    int getCount();
    Object getItem(int position);
    long getItemId(int position);
    boolean isEmpty();
}
