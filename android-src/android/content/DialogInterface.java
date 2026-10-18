package android.content;

/** android.content.DialogInterface (stand-in). */
public interface DialogInterface {
    int BUTTON_POSITIVE = -1;
    int BUTTON_NEGATIVE = -2;
    int BUTTON_NEUTRAL = -3;

    void dismiss();
    void cancel();

    interface OnClickListener {
        void onClick(DialogInterface dialog, int which);
    }
}
