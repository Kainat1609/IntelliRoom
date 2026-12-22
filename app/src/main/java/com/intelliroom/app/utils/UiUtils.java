package com.intelliroom.app.utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

public final class UiUtils {
    private UiUtils() {}

    public static String text(EditText e) {
        return e.getText() == null ? "" : e.getText().toString();
    }

    /**
     * Shows or clears the red error under a field.
     * When cleared, the error space is removed again so the form stays compact.
     */
    public static void setError(TextInputLayout layout, String message) {
        if (message == null) {
            layout.setError(null);
            layout.setErrorEnabled(false);
        } else {
            layout.setError(message);
        }
    }

    /** Removes the red error as soon as the user edits the field again. */
    public static void clearErrorOnType(final TextInputLayout layout) {
        EditText e = layout.getEditText();
        if (e == null) return;
        e.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { setError(layout, null); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    public static void snack(View anyView, String message) {
        Snackbar.make(anyView, message, Snackbar.LENGTH_LONG).show();
    }
}
