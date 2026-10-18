package android.text;

/** android.text.Editable (stand-in): the text of an EditText. */
public interface Editable extends CharSequence {
    Editable append(CharSequence text);
    void clear();
}
