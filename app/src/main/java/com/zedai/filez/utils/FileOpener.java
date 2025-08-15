package com.zedai.filez.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;

public class FileOpener {

    private static final String TAG = "FileOpener";

    public static void openFile(Context context, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".provider",
                    file
            );

            String mimeType = context.getContentResolver().getType(uri);
            if (mimeType == null) {
                mimeType = FileMimeTypeUtils.getMimeType(file);
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mimeType);
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(intent, "Open with"));
        } catch (Exception e) {
            Toast.makeText(context, "No app found to open this file", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error opening file: " + file.getAbsolutePath(), e);
        }
    }
}
