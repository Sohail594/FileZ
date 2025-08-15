package com.zedai.filez.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

public class PermissionUtils {

    /**
     * Checks if the app has external storage management permission (for Android R and above).
     *
     * @return true if permission is granted, false otherwise.
     */
    public static boolean hasManageAllFilesPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return true; // Permissions handled differently for < Android R
    }

    /**
     * Shows a dialog to request "All Files Access" permission.
     *
     * @param activity The activity context.
     */
    public static void showManageAllFilesPermissionDialog(final Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Storage Access Needed")
                .setMessage("This app needs full access to your storage to manage files. Please grant \"All Files Access\" on the next screen.")
                .setCancelable(false)
                .setPositiveButton("Grant Access", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
                    intent.setData(uri);
                    activity.startActivity(intent);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    Toast.makeText(activity, "❌ Full storage access not granted.", Toast.LENGTH_SHORT).show();
                    activity.finish();
                })
                .show();
    }
}