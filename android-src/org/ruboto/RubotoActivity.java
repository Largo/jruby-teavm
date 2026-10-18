package org.ruboto;

/**
 * org.ruboto.RubotoActivity (Ruboto's own class, re-made for the simulated
 * phone). On a phone, Ruboto generates this Java class and it forwards every
 * Android callback to the Ruby object; here ruboto_sim.rb calls the Ruby
 * object directly, so this is an Activity with Ruboto's constants.
 */
public class RubotoActivity extends android.app.Activity {
    public static final String THEME_KEY = "RUBOTO_THEME";
    private final ScriptInfo scriptInfo = new ScriptInfo();

    public ScriptInfo getScriptInfo() { return scriptInfo; }
}
