package com.zedai.filez.managers;

import android.app.AlertDialog;
import android.content.Context;

import com.zedai.filez.dialogs.CreateFileDialog;
import com.zedai.filez.dialogs.CreateFolderDialog;
import com.zedai.filez.dialogs.RenameDialog;
import com.zedai.filez.utils.FileUtils;

import java.io.File;
import java.util.List;

public class DialogManager {

    private Context context;

    public DialogManager(Context context) {
        this.context = context;
    }

    public void showRenameDialog(File file, OnRenameListener listener) {
        RenameDialog.show(context, file, new RenameDialog.OnRenameListener() {
            @Override
            public void onRenameSuccess(File originalFile, File newFile) {
                if (listener != null) {
                    listener.onRenameComplete(originalFile, newFile, true, "Renamed");
                }
            }

            @Override
            public void onRenameFailed(String message) {
                if (listener != null) {
                    listener.onRenameComplete(null, null, false, message);
                }
            }
        });
    }

    public void showCreateFileDialog(File currentDirectory, OnFileCreatedListener listener) {
        CreateFileDialog.show(context, currentDirectory, new CreateFileDialog.OnFileCreatedListener() {
            @Override
            public void onFileCreated(File newFile) {
                if (listener != null) {
                    listener.onFileCreated(newFile, true, "File Created");
                }
            }

            @Override
            public void onFileCreationFailed(String message) {
                if (listener != null) {
                    listener.onFileCreated(null, false, message);
                }
            }
        });
    }

    public void showCreateFolderDialog(File currentDirectory, OnFolderCreatedListener listener) {
        CreateFolderDialog.show(context, currentDirectory, new CreateFolderDialog.OnFolderCreatedListener() {
            @Override
            public void onFolderCreated(File newFolder) {
                if (listener != null) {
                    listener.onFolderCreated(newFolder, true, "Folder Created");
                }
            }

            @Override
            public void onFolderCreationFailed(String message) {
                if (listener != null) {
                    listener.onFolderCreated(null, false, message);
                }
            }
        });
    }

    public void showDeleteConfirmationDialog(List<File> filesToDelete, OnDeleteListener listener) {
        if (filesToDelete == null || filesToDelete.isEmpty()) {
            if (listener != null) {
                listener.onDeleteComplete(false, "No files selected for deletion.");
            }
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle("Delete")
                .setMessage("Delete selected " + filesToDelete.size() + " file(s)?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = true;
                    for (File file : filesToDelete) {
                        success &= FileUtils.deleteRecursive(file);
                    }
                    if (listener != null) {
                        listener.onDeleteComplete(success, success ? "Files Deleted" : "Some files couldn't be deleted");
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    if (listener != null) {
                        listener.onDeleteComplete(false, "Deletion cancelled.");
                    }
                })
                .show();
    }
    // --- End Interfaces ---

    // --- Interfaces for Callbacks ---
    public interface OnRenameListener {
        void onRenameComplete(File originalFile, File newFile, boolean success, String message);
    }

    public interface OnFileCreatedListener {
        void onFileCreated(File newFile, boolean success, String message);
    }

    public interface OnFolderCreatedListener {
        void onFolderCreated(File newFolder, boolean success, String message);
    }

    public interface OnDeleteListener {
        void onDeleteComplete(boolean success, String message);
    }
}