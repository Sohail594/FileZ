package com.zedai.filez.managers;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.zedai.filez.model.ClipboardAction;
import com.zedai.filez.utils.FileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileClipboardManager {

    private final String TAG = "FileClipboardManager";
    private Context context;
    private List<File> clipboardFiles = new ArrayList<>();
    private ClipboardAction clipboardAction = null;
    private OnClipboardActionListener listener;

    public FileClipboardManager(Context context, OnClipboardActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setClipboard(List<File> files, ClipboardAction action) {
        this.clipboardFiles.clear();
        this.clipboardFiles.addAll(files);
        this.clipboardAction = action;
        Log.wtf(TAG, "setClipboard: Clipboard now has " + files.size() + " files, action: " + action);
        // After setting the clipboard, notify any listeners that the clipboard state has changed
        // This is crucial for updating UI elements like the "paste" button.
        if (listener != null) {
            listener.onClipboardStateChanged(true); // Indicate clipboard now has items
        }
    }

    public void clearClipboard() {
        this.clipboardFiles.clear();
        this.clipboardAction = null;
        Log.wtf(TAG, "clearClipboard: Clipboard cleared.");
        // After clearing the clipboard, notify any listeners that the clipboard state has changed
        if (listener != null) {
            listener.onClipboardStateChanged(false); // Indicate clipboard is now empty
        }
    }

    // *** NEW METHOD ADDED ***
    public boolean hasItemsToPaste() {
        boolean hasItems = !clipboardFiles.isEmpty();
        Log.wtf(TAG, "hasItemsToPaste() called, returning: " + hasItems);
        return hasItems;
    }

    // *** NEW METHOD ADDED ***
    public ClipboardAction getClipboardAction() {
        return clipboardAction;
    }

    public void paste(File currentDirectory) {
        if (clipboardFiles.isEmpty() || clipboardAction == null) {
            Toast.makeText(context, "Nothing to paste", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onPasteComplete(false, "Nothing to paste.");
            }
            return;
        }

        boolean success = true;
        List<File> successfullyMovedFiles = new ArrayList<>(); // Track files moved to delete source

        for (File sourceFile : clipboardFiles) {
            // Check if attempting to paste into itself or a child directory
            if (currentDirectory.getAbsolutePath().startsWith(sourceFile.getAbsolutePath()) && sourceFile.isDirectory()) {
                Toast.makeText(context, "Cannot paste '" + sourceFile.getName() + "' into itself or a sub-directory.", Toast.LENGTH_LONG).show();
                success = false;
                continue;
            }

            File destFile = new File(currentDirectory, sourceFile.getName());
            if (destFile.exists()) {
                Toast.makeText(context, "File already exists: " + destFile.getName(), Toast.LENGTH_SHORT).show();
                success = false; // Mark overall operation as not fully successful
                continue;
            }

            try {
                boolean currentFileOperationSuccess;
                if (sourceFile.isDirectory()) {
                    currentFileOperationSuccess = FileUtils.copyDirectory(sourceFile, destFile);
                } else {
                    currentFileOperationSuccess = FileUtils.copyFile(sourceFile, destFile);
                }

                if (currentFileOperationSuccess && clipboardAction == ClipboardAction.MOVE) {
                    successfullyMovedFiles.add(sourceFile); // Add to list for deletion
                } else if (!currentFileOperationSuccess) {
                    success = false; // If one file fails, overall fails
                    Log.e(TAG, "Failed to copy/move: " + sourceFile.getAbsolutePath());
                }

            } catch (Exception e) {
                Log.e(TAG, "Paste failed for: " + sourceFile.getAbsolutePath(), e);
                success = false;
            }
        }

        // Perform deletions for MOVE operation only after all copies are attempted
        if (clipboardAction == ClipboardAction.MOVE && success) { // Only delete sources if all copies were successful
            for (File movedFile : successfullyMovedFiles) {
                if (!FileUtils.deleteRecursive(movedFile)) {
                    Log.e(TAG, "Failed to delete source file after move: " + movedFile.getAbsolutePath());
                    // This is a post-copy cleanup, overall operation might still be considered 'successful' from user's perspective if copy worked
                }
            }
        } else if (clipboardAction == ClipboardAction.MOVE && !success) {
            // If the move operation was not entirely successful (e.g., some files failed to copy),
            // we should NOT delete the source files for those failures.
            // The logic above ensures deletion only if copy was successful for that specific file.
        }

        String message = success ?
                clipboardAction.name() + " complete" :
                "Some files couldn't be " + clipboardAction.name().toLowerCase() + ".";

        clearClipboard(); // Clear clipboard after operation
        if (listener != null) {
            listener.onPasteComplete(success, message);
        }
    }

    public interface OnClipboardActionListener {
        void onPasteComplete(boolean success, String message);

        // *** NEW METHOD ADDED to notify about clipboard state changes ***
        void onClipboardStateChanged(boolean hasItems);
    }
}