package android.os;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** android.os.Bundle (stand-in): a map of String keys to simple values. */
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

    public String getString(String key) { Object v = map.get(key); return v instanceof String ? (String) v : null; }
    public String getString(String key, String def) { String v = getString(key); return v == null ? def : v; }
    public int getInt(String key) { return getInt(key, 0); }
    // any number: a Ruby Integer reaches Java as an int or a long, depending on the overload JRuby picks
    public int getInt(String key, int def) { Object v = map.get(key); return v instanceof Number && !(v instanceof Double || v instanceof Float) ? ((Number) v).intValue() : def; }
    public long getLong(String key) { return getLong(key, 0L); }
    public long getLong(String key, long def) { Object v = map.get(key); return v instanceof Number && !(v instanceof Double || v instanceof Float) ? ((Number) v).longValue() : def; }
    public double getDouble(String key) { return getDouble(key, 0.0); }
    public double getDouble(String key, double def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).doubleValue() : def; }
    public float getFloat(String key) { return getFloat(key, 0f); }
    public float getFloat(String key, float def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).floatValue() : def; }
    public boolean getBoolean(String key) { return getBoolean(key, false); }
    public boolean getBoolean(String key, boolean def) { Object v = map.get(key); return v instanceof Boolean ? (Boolean) v : def; }

    public boolean containsKey(String key) { return map.containsKey(key); }
    public void remove(String key) { map.remove(key); }
    public Set<String> keySet() { return map.keySet(); }
    public int size() { return map.size(); }
    public boolean isEmpty() { return map.isEmpty(); }
    public void clear() { map.clear(); }

    @Override public String toString() { return "Bundle[" + map + "]"; }
}
