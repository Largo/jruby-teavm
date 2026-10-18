package android.widget;

import android.content.Context;
import android.view.View;
import org.chunkybacon.sim.Json;

/** android.widget.ProgressBar (stand-in). */
public class ProgressBar extends View {
    private int max = 100;
    private int progress = 0;
    private boolean indeterminate = false;

    public ProgressBar(Context context) { super(context); }

    public int getMax() { return max; }
    public void setMax(int max) { this.max = max; if (progress > max) progress = max; }
    public int getProgress() { return progress; }
    public void setProgress(int p) { progress = Math.max(0, Math.min(max, p)); progressChanged(false); }
    public boolean isIndeterminate() { return indeterminate; }
    public void setIndeterminate(boolean i) { indeterminate = i; }
    void progressChanged(boolean fromUser) {}

    @Override public void describe(Json j) {
        super.describe(j);
        j.put("max", max).put("progress", progress);
        if (indeterminate) j.put("indeterminate", true);
    }

    @Override protected String kind() { return "ProgressBar"; }
}
