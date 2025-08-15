package com.zedai.filez.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MediaStoreUtils {

    public static List<File> getImageFiles(Context context) {
        return queryFilesFromMediaStore(
                context,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                null, // selection (no filter)
                null  // selectionArgs (no arguments)
        );
    }

    public static List<File> getVideoFiles(Context context) {
        return queryFilesFromMediaStore(
                context,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                null, // selection
                null  // selectionArgs
        );
    }

    public static List<File> getAudioFiles(Context context) {
        return queryFilesFromMediaStore(
                context,
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                null, // selection
                null  // selectionArgs
        );
    }

    public static List<File> getDocumentFiles(Context context) {
        String[] mimeTypes = {
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "text/plain"
        };

        String selection = "";
        for (int i = 0; i < mimeTypes.length; i++) {
            selection += MediaStore.Files.FileColumns.MIME_TYPE + "=?";
            if (i < mimeTypes.length - 1) {
                selection += " OR ";
            }
        }

        return queryFilesFromMediaStore(
                context,
                MediaStore.Files.getContentUri("external"),
                selection,
                mimeTypes // This is already correct
        );
    }

    public static List<File> getApkFiles(Context context) {
        String[] mimeTypes = {
                "application/vnd.android.package-archive"
        };

        String selection = MediaStore.Files.FileColumns.MIME_TYPE + " = ?";
        return queryFilesFromMediaStore(
                context,
                MediaStore.Files.getContentUri("external"),
                selection,
                mimeTypes
        );
    }

    public static List<File> getArchiveFiles(Context context) {
        String[] mimeTypes = {
                "application/zip",
                "application/x-zip-compressed",
                "application/rar",
                "application/x-rar-compressed",
                "application/x-7z-compressed",
                "application/x-tar",
                "application/gzip",
                "application/x-bzip2"
        };

        StringBuilder selectionBuilder = new StringBuilder();
        for (int i = 0; i < mimeTypes.length; i++) {
            selectionBuilder.append(MediaStore.Files.FileColumns.MIME_TYPE).append("=?");
            if (i < mimeTypes.length - 1) {
                selectionBuilder.append(" OR ");
            }
        }
        String selection = selectionBuilder.toString();

        return queryFilesFromMediaStore(
                context,
                MediaStore.Files.getContentUri("external"),
                selection,
                mimeTypes
        );
    }

    public static List<File> getRecentFiles(Context context) {
        return queryFilesFromMediaStore(
                context,
                MediaStore.Files.getContentUri("external"),
                null, // selection (no filter)
                null, // selectionArgs (no arguments)
                MediaStore.MediaColumns.DATE_MODIFIED + " DESC" // Order by last modified, newest first
        );
    }


    // --- This overloaded method is correct as is ---
    private static List<File> queryFilesFromMediaStore(Context context, Uri contentUri, String selection, String[] selectionArgs) {
        // Calls the main query method with a default sort order
        return queryFilesFromMediaStore(context, contentUri, selection, selectionArgs, MediaStore.MediaColumns.DATE_ADDED + " DESC");
    }

    public static List<File> getDownloadFiles(Context context) {
        String sortOrder = MediaStore.Downloads.DATE_ADDED + " DESC"; // Sort by newest first

        // No specific selection criteria needed, as MediaStore.Downloads.EXTERNAL_CONTENT_URI
        // already points to the Downloads collection.
        return queryFilesFromMediaStore(
                context,
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                null, // selection (no specific filter, get all downloads)
                null, // selectionArgs
                sortOrder
        );
    }

    // --- This is the main query method ---
    private static List<File> queryFilesFromMediaStore(Context context, Uri contentUri, String selection, String[] selectionArgs, String sortOrder) {
        List<File> files = new ArrayList<>();
        String[] projection = {MediaStore.MediaColumns.DATA};

        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(
                    contentUri,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
            );

            if (cursor != null) {
                int dataColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATA);
                if (dataColumn == -1) {
                    Log.e("MediaStoreUtils", "MediaStore.MediaColumns.DATA column not found in cursor for URI: " + contentUri);
                    return files;
                }
                while (cursor.moveToNext()) {
                    String path = cursor.getString(dataColumn);
                    if (path != null) {
                        File file = new File(path);
                        if (file.exists()) {
                            files.add(file);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e("MediaStoreUtils", "Error querying MediaStore for URI: " + contentUri, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return files;
    }
}