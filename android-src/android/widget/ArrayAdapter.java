package android.widget;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/** android.widget.ArrayAdapter (stand-in): the items of a ListView or Spinner, shown by toString. */
public class ArrayAdapter<T> extends BaseAdapter {
    private final List<T> items;
    private int dropDownResource;

    public ArrayAdapter(Context context, int resource) { this.items = new ArrayList<>(); }
    public ArrayAdapter(Context context, int resource, List<T> objects) { this.items = new ArrayList<>(objects); }
    public ArrayAdapter(Context context, int resource, T[] objects) { this.items = new ArrayList<>(Arrays.asList(objects)); }

    public int getCount() { return items.size(); }
    public T getItem(int position) { return items.get(position); }
    public int getPosition(T item) { return items.indexOf(item); }
    public void add(T item) { items.add(item); }
    public void addAll(Collection<? extends T> c) { items.addAll(c); }
    public void insert(T item, int index) { items.add(index, item); }
    public void remove(T item) { items.remove(item); }
    public void clear() { items.clear(); }
    public void setDropDownViewResource(int resource) { dropDownResource = resource; }
}
