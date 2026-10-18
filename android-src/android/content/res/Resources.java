package android.content.res;

/** android.content.res.Resources (stand-in): only the configuration. */
public class Resources {
    public static final Resources INSTANCE = new Resources();
    private final Configuration configuration = new Configuration();
    public Configuration getConfiguration() { return configuration; }
}
