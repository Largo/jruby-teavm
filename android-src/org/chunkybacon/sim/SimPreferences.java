package org.chunkybacon.sim;

import android.content.SharedPreferences;
import java.util.HashMap;
import java.util.Map;

/** SharedPreferences of the simulated phone: kept while the page is open (the app's data). */
public final class SimPreferences implements SharedPreferences {
    final Map<String, Object> values = new HashMap<>();

    public String getString(String key, String defValue) { Object v = values.get(key); return v instanceof String ? (String) v : defValue; }
    public int getInt(String key, int defValue) { Object v = values.get(key); return v instanceof Integer ? (Integer) v : defValue; }
    public long getLong(String key, long defValue) { Object v = values.get(key); return v instanceof Long ? (Long) v : defValue; }
    public float getFloat(String key, float defValue) { Object v = values.get(key); return v instanceof Float ? (Float) v : defValue; }
    public boolean getBoolean(String key, boolean defValue) { Object v = values.get(key); return v instanceof Boolean ? (Boolean) v : defValue; }
    public boolean contains(String key) { return values.containsKey(key); }
    public Map<String, ?> getAll() { return new HashMap<>(values); }
    public SharedPreferences.Editor edit() { return new SimEditor(this); }

    public static final class SimEditor implements SharedPreferences.Editor {
        private final SimPreferences prefs;
        private final Map<String, Object> changes = new HashMap<>();
        private boolean clear = false;
        SimEditor(SimPreferences prefs) { this.prefs = prefs; }
        public SharedPreferences.Editor putString(String key, String value) { changes.put(key, value); return this; }
        public SharedPreferences.Editor putInt(String key, int value) { changes.put(key, value); return this; }
        public SharedPreferences.Editor putLong(String key, long value) { changes.put(key, value); return this; }
        public SharedPreferences.Editor putFloat(String key, float value) { changes.put(key, value); return this; }
        public SharedPreferences.Editor putBoolean(String key, boolean value) { changes.put(key, value); return this; }
        public SharedPreferences.Editor remove(String key) { changes.put(key, this); return this; }
        public SharedPreferences.Editor clear() { clear = true; return this; }
        public boolean commit() {
            if (clear) prefs.values.clear();
            for (Map.Entry<String, Object> e : changes.entrySet()) {
                if (e.getValue() == this || e.getValue() == null) prefs.values.remove(e.getKey());
                else prefs.values.put(e.getKey(), e.getValue());
            }
            changes.clear();
            clear = false;
            return true;
        }
        public void apply() { commit(); }
    }
}
