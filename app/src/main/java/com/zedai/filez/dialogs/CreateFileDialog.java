package com.zedai.filez.dialogs;

import android.content.Context;

import com.zedai.filez.utils.DialogInputHelper;
import com.zedai.filez.utils.FileUtils;

import java.io.File;

public class CreateFileDialog {

    public static void show(Context context, File currentDirectory, OnFileCreatedListener listener) {
        DialogInputHelper.showTextInputDialog(
                context,
                "Create File",
                "Enter File Name (with extension)",
                "Create",
                fileName -> {
                    if (fileName.isEmpty()) {
                        listener.onFileCreationFailed("File name can't be empty");
                        return;
                    }

                    File newFile = FileUtils.createFile(currentDirectory, fileName);
                    if (newFile != null) {
                        listener.onFileCreated(newFile);
                    } else {
                        // FileUtils.createFile already logs error, here we provide a user-friendly message
                        listener.onFileCreationFailed("Failed to create file, or file already exists.");
                    }
                }, null
        );
    }

    public interface OnFileCreatedListener {
        void onFileCreated(File newFile);

        void onFileCreationFailed(String message);
    }
}