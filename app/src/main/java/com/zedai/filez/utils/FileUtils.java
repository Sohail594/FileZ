package com.zedai.filez.utils;

import android.content.Context;
import android.util.Log;
import android.util.TypedValue;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;

import com.zedai.filez.model.SearchResult;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class FileUtils {

    private static final String TAG = "FileUtils";

    /**
     * Copies a file from source to destination.
     *
     * @param source The source file.
     * @param dest   The destination file.
     * @return true if successful, false otherwise.
     */
    public static boolean copyFile(File source, File dest) {
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Failed to copy file: " + source.getAbsolutePath() + " to " + dest.getAbsolutePath(), e);
            return false;
        }
    }

    /**
     * Copies a directory and its contents recursively.
     *
     * @param sourceDir The source directory.
     * @param destDir   The destination directory.
     * @return true if successful, false otherwise.
     */
    public static boolean copyDirectory(File sourceDir, File destDir) {
        if (!destDir.mkdirs()) { // Ensure destination directory exists
            Log.e(TAG, "Failed to create destination directory: " + destDir.getAbsolutePath());
            return false;
        }

        File[] files = sourceDir.listFiles();
        if (files != null) {
            for (File file : files) {
                File newDest = new File(destDir, file.getName());
                if (file.isDirectory()) {
                    if (!copyDirectory(file, newDest)) return false;
                } else {
                    if (!copyFile(file, newDest)) return false;
                }
            }
        }
        return true;
    }

    /**
     * Deletes a file or directory recursively.
     *
     * @param fileOrDir The file or directory to delete.
     * @return true if successful, false otherwise.
     */
    public static boolean deleteRecursive(File fileOrDir) {
        if (!fileOrDir.exists()) return true;

        boolean success = true;

        if (fileOrDir.isDirectory()) {
            File[] children = fileOrDir.listFiles();
            if (children != null) {
                for (File child : children) {
                    success &= deleteRecursive(child);
                }
            }
        }

        try {
            if (!fileOrDir.delete()) {
                success = false;
                Log.e(TAG, "Failed to delete: " + fileOrDir.getAbsolutePath());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting: " + fileOrDir.getAbsolutePath(), e);
            success = false;
        }
        return success;
    }

    /**
     * Creates a new empty file.
     *
     * @param directory The directory where the file will be created.
     * @param fileName  The name of the file.
     * @return The created File object, or null if creation failed.
     */
    public static File createFile(File directory, String fileName) {
        File newFile = new File(directory, fileName);
        try {
            if (newFile.exists()) {
                Log.w(TAG, "File already exists: " + newFile.getAbsolutePath());
                return null; // Or throw an exception
            } else if (newFile.createNewFile()) {
                return newFile;
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to create file: " + newFile.getAbsolutePath(), e);
        }
        return null;
    }

    /**
     * Creates a new directory.
     *
     * @param directory  The parent directory.
     * @param folderName The name of the new folder.
     * @return The created File object, or null if creation failed.
     */
    public static File createFolder(File directory, String folderName) {
        File newFolder = new File(directory, folderName);
        if (newFolder.exists()) {
            Log.w(TAG, "Folder already exists: " + newFolder.getAbsolutePath());
            return null;
        } else if (newFolder.mkdir()) {
            return newFolder;
        }
        Log.e(TAG, "Failed to create folder: " + newFolder.getAbsolutePath());
        return null;
    }

    /**
     * Renames a file or folder.
     *
     * @param oldFile The file or folder to rename.
     * @param newName The new name.
     * @return true if successful, false otherwise.
     */
    public static boolean renameFile(File oldFile, String newName) {
        File newFile = new File(oldFile.getParent(), newName);
        if (newFile.exists()) {
            Log.w(TAG, "A file/folder with the new name already exists: " + newFile.getAbsolutePath());
            return false;
        }
        return oldFile.renameTo(newFile);
    }

    public static List<SearchResult> searchFilesRecursively(File directory, String query) {
        List<SearchResult> results = new ArrayList<>();
        if (directory == null || !directory.exists() || !directory.canRead()) return results;

        File[] files = directory.listFiles();
        if (files == null) return results;

        for (File file : files) {
            if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(new SearchResult(file, file.getParent()));
            }
            if (file.isDirectory()) {
                results.addAll(searchFilesRecursively(file, query)); // Recursive
            }
        }
        return results;
    }

    @ColorInt
    public static int getThemeColor(Context context, @AttrRes int attr) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attr, typedValue, true);
        return typedValue.data;
    }


}