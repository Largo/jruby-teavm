package android.graphics;

/** android.graphics.Color (stand-in): ARGB ints. */
public class Color {
    public static final int BLACK = 0xFF000000;
    public static final int DKGRAY = 0xFF444444;
    public static final int GRAY = 0xFF888888;
    public static final int LTGRAY = 0xFFCCCCCC;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int RED = 0xFFFF0000;
    public static final int GREEN = 0xFF00FF00;
    public static final int BLUE = 0xFF0000FF;
    public static final int YELLOW = 0xFFFFFF00;
    public static final int CYAN = 0xFF00FFFF;
    public static final int MAGENTA = 0xFFFF00FF;
    public static final int TRANSPARENT = 0;

    public static int rgb(int r, int g, int b) { return argb(255, r, g, b); }
    public static int argb(int a, int r, int g, int b) { return (a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255); }
    public static int red(int c) { return (c >> 16) & 255; }
    public static int green(int c) { return (c >> 8) & 255; }
    public static int blue(int c) { return c & 255; }
    public static int alpha(int c) { return (c >>> 24); }

    public static int parseColor(String s) {
        if (s.startsWith("#")) {
            long v = Long.parseLong(s.substring(1), 16);
            if (s.length() == 7) v |= 0xFF000000L;
            else if (s.length() != 9) throw new IllegalArgumentException("Unknown color");
            return (int) v;
        }
        switch (s.toLowerCase()) {
            case "black": return BLACK; case "white": return WHITE; case "red": return RED; case "green": return GREEN;
            case "blue": return BLUE; case "yellow": return YELLOW; case "gray": case "grey": return GRAY;
            case "cyan": return CYAN; case "magenta": return MAGENTA;
            default: throw new IllegalArgumentException("Unknown color");
        }
    }
}
