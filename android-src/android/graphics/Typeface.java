package android.graphics;

/** android.graphics.Typeface (stand-in): the font family and style a TextView draws with. */
public class Typeface {
    public static final int NORMAL = 0, BOLD = 1, ITALIC = 2, BOLD_ITALIC = 3;
    public static final Typeface DEFAULT = new Typeface("sans-serif", NORMAL);
    public static final Typeface DEFAULT_BOLD = new Typeface("sans-serif", BOLD);
    public static final Typeface SANS_SERIF = DEFAULT;
    public static final Typeface SERIF = new Typeface("serif", NORMAL);
    public static final Typeface MONOSPACE = new Typeface("monospace", NORMAL);

    private final String family;
    private final int style;
    private Typeface(String family, int style) { this.family = family; this.style = style; }

    public static Typeface create(Typeface family, int style) { return new Typeface(family == null ? "sans-serif" : family.family, style); }
    public static Typeface create(String family, int style) { return new Typeface(family, style); }
    public int getStyle() { return style; }
    public String getFamily() { return family; }
    public boolean isBold() { return (style & BOLD) != 0; }
    public boolean isItalic() { return (style & ITALIC) != 0; }
}
