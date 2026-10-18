package android.widget;

import android.content.Context;

/** android.widget.ListView (stand-in): a scrolling list of an adapter's items. */
public class ListView extends AdapterView<ListAdapter> {
    private ListAdapter adapter;

    public ListView(Context context) { super(context); }

    public ListAdapter getAdapter() { return adapter; }
    public void setAdapter(ListAdapter adapter) { this.adapter = adapter; }

    @Override protected String kind() { return "ListView"; }
}
