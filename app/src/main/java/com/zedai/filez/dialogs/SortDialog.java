package com.zedai.filez.dialogs;

import android.content.Context;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

public class SortDialog {

    public static void showSortOptionsDialog(Context context, int currentSortOrder, boolean showHiddenFiles, OnSortChangedListener listener) {
        final String[] sortOptions = {
                "Name (A-Z)",
                "Name (Z-A)",
                "Date (Oldest First)",
                "Date (Newest First)",
                "Size (Smallest First)",
                "Size (Largest First)",
                (showHiddenFiles ? "Hide Hidden Files" : "Show Hidden Files")
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Sort By");
        builder.setItems(sortOptions, (dialog, which) -> {
            boolean hiddenToggle = (which == sortOptions.length - 1);
            int newSortOrder = currentSortOrder;
            boolean newShowHidden = showHiddenFiles;

            if (hiddenToggle) {
                newShowHidden = !showHiddenFiles;
                Toast.makeText(context, newShowHidden ? "Showing hidden files" : "Hiding hidden files", Toast.LENGTH_SHORT).show();
            } else {
                newSortOrder = which;
            }

            listener.onSortChanged(newSortOrder, newShowHidden);
        });
        builder.show();
    }

    public interface OnSortChangedListener {
        void onSortChanged(int newSortOrder, boolean showHiddenFiles);
    }
}
