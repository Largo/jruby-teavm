package android.os;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import org.chunkybacon.sim.Device;
import java.util.Map;
import java.util.Set;

/**
 * android.os.Bundle (stand-in): a map of String keys to simple values. Typed as
 * Android's is: getInt finds only an int - a value of another type gives the
 * default and a warning in logcat (a Ruby Integer reaches putExtra/put as a long).
 */
public class Bundle {
    private final Map<String, Object> map = new LinkedHashMap<>();

    public Bundle() {}

    public void putString(String key, String value) { map.put(key, value); }
    public void putInt(String key, int value) { map.put(key, value); }
    public void putLong(String key, long value) { map.put(key, value); }
    public void putDouble(String key, double value) { map.put(key, value); }
    public void putFloat(String key, float value) { map.put(key, value); }
    public void putBoolean(String key, boolean value) { map.put(key, value); }
    public void putAll(Bundle other) { map.putAll(other.map); }

    public String getString(String key) { Object v = map.get(key); return v instanceof String ? (String) v : wrong(key, "String", v, null); }
    public String getString(String key, String def) { String v = getString(key); return v == null ? def : v; }
    public int getInt(String key) { return getInt(key, 0); }
    public int getInt(String key, int def) { Object v = map.get(key); return v instanceof Integer ? (Integer) v : wrong(key, "Integer", v, def); }
    public long getLong(String key) { return getLong(key, 0L); }
    public long getLong(String key, long def) { Object v = map.get(key); return v instanceof Long ? (Long) v : wrong(key, "Long", v, def); }
    public double getDouble(String key) { return getDouble(key, 0.0); }
    public double getDouble(String key, double def) { Object v = map.get(key); return v instanceof Double ? (Double) v : wrong(key, "Double", v, def); }
    public float getFloat(String key) { return getFloat(key, 0f); }
    public float getFloat(String key, float def) { Object v = map.get(key); return v instanceof Float ? (Float) v : wrong(key, "Float", v, def); }
    public boolean getBoolean(String key) { return getBoolean(key, false); }
    public boolean getBoolean(String key, boolean def) { Object v = map.get(key); return v instanceof Boolean ? (Boolean) v : wrong(key, "Boolean", v, def); }

    public void putStringArrayList(String key, ArrayList<String> value) { map.put(key, value == null ? null : new ArrayList<>(value)); }
    public void putIntegerArrayList(String key, ArrayList<Integer> value) { map.put(key, value == null ? null : new ArrayList<>(value)); }
    public void putStringArray(String key, String[] value) { map.put(key, value == null ? null : value.clone()); }
    public void putIntArray(String key, int[] value) { map.put(key, value == null ? null : value.clone()); }
    public void putBundle(String key, Bundle value) { map.put(key, value); }

    @SuppressWarnings("unchecked")
    public ArrayList<String> getStringArrayList(String key) { return typedList(key, "ArrayList<String>"); }
    @SuppressWarnings("unchecked")
    public ArrayList<Integer> getIntegerArrayList(String key) { return typedList(key, "ArrayList<Integer>"); }
    public String[] getStringArray(String key) { Object v = map.get(key); return v instanceof String[] ? (String[]) v : wrong(key, "String[]", v, null); }
    public int[] getIntArray(String key) { Object v = map.get(key); return v instanceof int[] ? (int[]) v : wrong(key, "int[]", v, null); }
    public Bundle getBundle(String key) { Object v = map.get(key); return v instanceof Bundle ? (Bundle) v : wrong(key, "Bundle", v, null); }

    @SuppressWarnings("unchecked")
    private <V> ArrayList<V> typedList(String key, String typeName) {
        Object v = map.get(key);
        return v instanceof ArrayList ? (ArrayList<V>) v : wrong(key, typeName, v, null);
    }

    // Android's BaseBundle: a value of another type is a ClassCastException it catches and logs
    private static <V> V wrong(String key, String typeName, Object v, V def) {
        if (v != null) {
            Device.log("W", "Bundle", "Key " + key + " expected " + typeName + " but value was a "
                    + v.getClass().getName() + ".  The default value " + def + " was returned.");
        }
        return def;
    }

    public boolean containsKey(String key) { return map.containsKey(key); }
    public void remove(String key) { map.remove(key); }
    public Set<String> keySet() { return map.keySet(); }
    public int size() { return map.size(); }
    public boolean isEmpty() { return map.isEmpty(); }
    public void clear() { map.clear(); }

    @Override public String toString() { return "Bundle[" + map + "]"; }
}
