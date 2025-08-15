package com.zedai.filez.dialogs;

import android.content.Context;

import com.zedai.filez.utils.DialogInputHelper;
import com.zedai.filez.utils.FileUtils;

import java.io.File;

public class RenameDialog {

    public static void show(Context context, File fileToRename, OnRenameListener listener) {
        DialogInputHelper.showTextInputDialog(
                context,
                "Rename File/Folder",
                null, // Hint is not needed since we pre-fill
                "Rename",
                input -> {
                    String newName = input.trim();
                    if (newName.isEmpty()) {
                        listener.onRenameFailed("Name cannot be empty");
                        return;
                    }

                    if (FileUtils.renameFile(fileToRename, newName)) {
                        File newFile = new File(fileToRename.getParent(), newName);
                        listener.onRenameSuccess(fileToRename, newFile);
                    } else {
                        listener.onRenameFailed("Rename failed. Maybe a file with that name already exists or name is invalid.");
                    }
                },
                fileToRename.getName()  // Prefill with current file name
        );
    }

    public interface OnRenameListener {
        void onRenameSuccess(File originalFile, File newFile);

        void onRenameFailed(String message);
    }
}
