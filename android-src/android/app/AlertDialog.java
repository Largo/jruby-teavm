package android.app;

import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import org.chunkybacon.sim.Json;

/** android.app.AlertDialog (stand-in): title, message, a list of items or a view, up to three buttons. */
public class AlertDialog extends Dialog {
    private CharSequence message;
    private final CharSequence[] buttonText = new CharSequence[3];
    private final DialogInterface.OnClickListener[] buttonListener = new DialogInterface.OnClickListener[3];
    private CharSequence[] items;
    private DialogInterface.OnClickListener itemsListener;
    private View view;

    protected AlertDialog(Context context) { super(context); }

    public void setMessage(CharSequence message) { this.message = message; }
    public void setView(View view) { this.view = view; }
    @Override public View simView() { return view; }

    public void setButton(int which, CharSequence text, DialogInterface.OnClickListener listener) {
        int i = -which - 1;
        buttonText[i] = text;
        buttonListener[i] = listener;
    }

    /** the simulated finger: +which+ a BUTTON_* constant, or an item's index */
    public void simClick(int which) {
        DialogInterface.OnClickListener l = which >= 0 ? itemsListener : buttonListener[-which - 1];
        dismiss();
        if (l != null) l.onClick(this, which);
    }

    @Override public void describe(Json j) {
        super.describe(j);
        if (message != null) j.put("message", message.toString());
        if (items != null) {
            j.key("items").open('[');
            for (CharSequence s : items) j.value(String.valueOf(s));
            j.close(']');
        }
        if (view != null) { j.key("view").open('{'); view.describe(j); j.close('}'); }
        j.key("buttons").open('[');
        // Android's order on screen: neutral on the left, then negative, positive
        int[] order = { DialogInterface.BUTTON_NEUTRAL, DialogInterface.BUTTON_NEGATIVE, DialogInterface.BUTTON_POSITIVE };
        for (int which : order) {
            CharSequence t = buttonText[-which - 1];
            if (t != null) j.item().open('{').put("which", which).put("text", t.toString()).close('}');
        }
        j.close(']');
    }

    public static class Builder {
        private final AlertDialog dialog;

        public Builder(Context context) { dialog = new AlertDialog(context); }

        public Builder setTitle(CharSequence title) { dialog.setTitle(title); return this; }
        public Builder setMessage(CharSequence message) { dialog.setMessage(message); return this; }
        public Builder setView(View view) { dialog.setView(view); return this; }
        public Builder setCancelable(boolean cancelable) { dialog.setCancelable(cancelable); return this; }
        public Builder setPositiveButton(CharSequence text, DialogInterface.OnClickListener l) { dialog.setButton(DialogInterface.BUTTON_POSITIVE, text, l); return this; }
        public Builder setNegativeButton(CharSequence text, DialogInterface.OnClickListener l) { dialog.setButton(DialogInterface.BUTTON_NEGATIVE, text, l); return this; }
        public Builder setNeutralButton(CharSequence text, DialogInterface.OnClickListener l) { dialog.setButton(DialogInterface.BUTTON_NEUTRAL, text, l); return this; }
        public Builder setItems(CharSequence[] items, DialogInterface.OnClickListener l) { dialog.items = items; dialog.itemsListener = l; return this; }
        public AlertDialog create() { return dialog; }
        public AlertDialog show() { dialog.show(); return dialog; }
    }
}
