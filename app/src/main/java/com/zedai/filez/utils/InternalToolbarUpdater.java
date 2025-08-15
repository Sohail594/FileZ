package com.zedai.filez.utils;

import android.os.Environment;
import android.text.SpannableString;
import android.util.Log;
import android.widget.TextView;

import com.zedai.filez.MainActivity;

import java.io.File;

public class InternalToolbarUpdater {

    private static final String TAG = "InternalToolbarUpdater";

    public static void update(MainActivity mainActivity, File currentDirectory, TextView pathTextView) {
        File effectiveDirectory = (currentDirectory != null) ? currentDirectory : Environment.getExternalStorageDirectory();

        String toolbarTitle = getShortDisplayName(effectiveDirectory);
        mainActivity.setToolbarTitle(toolbarTitle);
        Log.wtf(TAG, "updateUIForCurrentDirectory: Setting toolbar title to: " + toolbarTitle);

        SpannableString styledPath = PathUtils.getStyledPathText(mainActivity, effectiveDirectory);
        pathTextView.setText(styledPath);
        Log.wtf(TAG, "updateUIForCurrentDirectory: Setting pathTextView to: " + styledPath);
    }

    public static String getShortDisplayName(File directory) {
        if (directory.equals(Environment.getExternalStorageDirectory())) {
            return "Internal Storage";
        } else if (directory.getName().isEmpty()) {
            return "/";
        } else {
            return directory.getName();
        }
    }
}
