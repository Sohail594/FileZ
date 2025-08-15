package com.zedai.filez.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.zedai.filez.R;

public class DialogInputHelper {

    public static void showTextInputDialog(
            Context context,
            String title,
            String hint,
            String positiveButtonText,
            OnTextConfirmedListener listener,
            @Nullable String prefill
    ) {
        View inputView = LayoutInflater.from(context).inflate(R.layout.dialog_input_text, null);
        EditText editText = inputView.findViewById(R.id.dialogEditText);

        if (hint != null) editText.setHint(hint);
        if (prefill != null) editText.setText(prefill);

        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(inputView)
                .setPositiveButton(positiveButtonText, (dialog, which) -> {
                    String input = editText.getText().toString().trim();
                    listener.onTextConfirmed(input);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public interface OnTextConfirmedListener {
        void onTextConfirmed(String input);
    }
}
