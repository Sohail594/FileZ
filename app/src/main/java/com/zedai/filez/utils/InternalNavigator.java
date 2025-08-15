package com.zedai.filez.utils;

import android.os.Environment;

import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleOwner;

import java.io.File;

public class InternalNavigator {

    private final Fragment fragment;
    private final DirectoryCallback callback;
    private File currentDirectory;

    public InternalNavigator(Fragment fragment, DirectoryCallback callback) {
        this.fragment = fragment;
        this.callback = callback;
    }

    public void setCurrentDirectory(File directory) {
        this.currentDirectory = directory;
    }

    public void setupBackPressedHandler(LifecycleOwner owner) {
        fragment.requireActivity().getOnBackPressedDispatcher().addCallback(owner, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!navigateUpDirectory()) {
                    setEnabled(false);
                    callback.onExit();
                }
            }
        });
    }

    public boolean navigateUpDirectory() {
        File rootDir = Environment.getExternalStorageDirectory();
        if (currentDirectory != null && !currentDirectory.equals(rootDir)) {
            File parent = currentDirectory.getParentFile();
            if (parent != null && parent.canRead()) {
                callback.onNavigateTo(parent);
                return true;
            }
        }
        return false;
    }

    public interface DirectoryCallback {
        void onNavigateTo(File directory);

        void onExit();
    }
}
