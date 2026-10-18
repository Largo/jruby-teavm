package org.chunkybacon.sim;

import org.ruboto.example.R;

/** The app's drawables by resource id (org.ruboto.example.R.drawable), for ImageView. */
public final class Drawables {
    private Drawables() {}

    private static final String[] NAMES = { "chunky", "saturn_v", "earthrise", "moonwalk", "blue_marble", "aurora", "hurricane" };

    public static String name(int id) {
        int i = id - R.drawable.chunky;
        return i >= 0 && i < NAMES.length ? NAMES[i] : null;
    }

    /** every drawable's id, in R's order */
    public static int[] all() {
        int[] ids = new int[NAMES.length];
        for (int i = 0; i < ids.length; i++) ids[i] = R.drawable.chunky + i;
        return ids;
    }
}
