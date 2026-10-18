package org.ruboto;

import android.content.Intent;

/** org.ruboto.ScriptInfo (Ruboto's own class, re-made for the simulated phone): which Ruby class backs a component. */
public class ScriptInfo {
    public static final String CLASS_NAME_KEY = "Ruboto Class Name";
    public static final String SCRIPT_NAME_KEY = "Ruboto Script Name";

    private String rubyClassName;
    private String scriptName;
    private Object rubyInstance;

    public void setFromIntent(Intent intent) {
        if (intent.hasExtra(CLASS_NAME_KEY)) rubyClassName = intent.getStringExtra(CLASS_NAME_KEY);
        if (intent.hasExtra(SCRIPT_NAME_KEY)) scriptName = intent.getStringExtra(SCRIPT_NAME_KEY);
    }
    public String getRubyClassName() { return rubyClassName; }
    public void setRubyClassName(String name) { rubyClassName = name; }
    public String getScriptName() { return scriptName; }
    public void setScriptName(String name) { scriptName = name; }
    public Object getRubyInstance() { return rubyInstance; }
    public void setRubyInstance(Object instance) { rubyInstance = instance; }
}
