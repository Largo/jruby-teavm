package android.widget;

/** android.widget.BaseAdapter (stand-in). */
public abstract class BaseAdapter implements ListAdapter, SpinnerAdapter {
    public long getItemId(int position) { return position; }
    public boolean isEmpty() { return getCount() == 0; }
    public void notifyDataSetChanged() {}
}
