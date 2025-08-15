package com.zedai.filez.dialogs;

import android.content.Context;

import com.zedai.filez.utils.DialogInputHelper;
import com.zedai.filez.utils.FileUtils;

import java.io.File;

public class CreateFolderDialog {

    public static void show(Context context, File currentDirectory, OnFolderCreatedListener listener) {
        DialogInputHelper.showTextInputDialog(
                context,
                "New Folder",
                "Folder Name",
                "Create",
                input -> {
                    if (input.isEmpty()) {
                        listener.onFolderCreationFailed("Folder name can't be empty");
                        return;
                    }

                    File newFolder = FileUtils.createFolder(currentDirectory, input);
                    if (newFolder != null) {
                        listener.onFolderCreated(newFolder);
                    } else {
                        listener.onFolderCreationFailed("Failed to create folder, or folder already exists.");
                    }
                }, null
        );
    }

    public interface OnFolderCreatedListener {
        void onFolderCreated(File newFolder);

        void onFolderCreationFailed(String message);
    }
}
