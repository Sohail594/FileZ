package com.zedai.filez.dialogs;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.zedai.filez.managers.DialogManager;
import com.zedai.filez.utils.FabMenuAnimator;

import java.io.File;

public class InternalFabController {

    private final FabMenuAnimator fabMenuAnimator;
    private final DialogManager dialogManager;
    private final Context context;
    private final OnItemCreatedListener listener;
    private File currentDirectory;

    public InternalFabController(View rootView, Context context, OnItemCreatedListener listener) {
        this.fabMenuAnimator = new FabMenuAnimator(
                rootView.findViewById(com.zedai.filez.R.id.mainFab),
                rootView.findViewById(com.zedai.filez.R.id.createFolderFab),
                rootView.findViewById(com.zedai.filez.R.id.createFileFab)
        );
        this.dialogManager = new DialogManager(context);
        this.context = context;
        this.listener = listener;
        setupListeners();
    }

    public void setCurrentDirectory(File directory) {
        this.currentDirectory = directory;
    }

    public FloatingActionButton getMainFab() {
        return fabMenuAnimator.getMainFab();
    }

    private void setupListeners() {
        fabMenuAnimator.getMainFab().setOnClickListener(v -> fabMenuAnimator.toggleFabMenu());

        fabMenuAnimator.getCreateFolderFab().setOnClickListener(v -> {
            fabMenuAnimator.toggleFabMenu();
            dialogManager.showCreateFolderDialog(currentDirectory, (newFolder, success, message) -> {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onItemCreated(newFolder, success, message);
                }
            });
        });

        fabMenuAnimator.getCreateFileFab().setOnClickListener(v -> {
            fabMenuAnimator.toggleFabMenu();
            dialogManager.showCreateFileDialog(currentDirectory, (newFile, success, message) -> {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                if (listener != null) {
                    listener.onItemCreated(newFile, success, message);
                }
            });
        });
    }

    public interface OnItemCreatedListener {
        void onItemCreated(File createdItem, boolean success, String message);
    }
}
