package android.text;

/** android.text.InputType (stand-in): the keyboard an EditText asks for. */
public interface InputType {
    int TYPE_CLASS_TEXT = 1;
    int TYPE_CLASS_NUMBER = 2;
    int TYPE_CLASS_PHONE = 3;
    int TYPE_NUMBER_FLAG_DECIMAL = 0x2000;
    int TYPE_NUMBER_FLAG_SIGNED = 0x1000;
    int TYPE_TEXT_VARIATION_PASSWORD = 0x80;
    int TYPE_TEXT_VARIATION_EMAIL_ADDRESS = 0x20;
    int TYPE_TEXT_FLAG_MULTI_LINE = 0x20000;
}
