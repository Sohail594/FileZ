package com.zedai.filez.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FileLister {

    public static void listFiles(File directory, boolean showHiddenFiles, int sortOrder, FileListCallback callback) {
        File[] files = directory.listFiles();
        List<File> result = new ArrayList<>();

        if (files != null) {
            for (File file : files) {
                if (!showHiddenFiles && file.isHidden()) continue;
                result.add(file);
            }
        }

        applySortOrder(result, sortOrder);
        callback.onFilesListed(result);
    }

    private static void applySortOrder(List<File> files, int sortOrder) {
        Collections.sort(files, (f1, f2) -> {
            // Directories first
            if (f1.isDirectory() && !f2.isDirectory()) return -1;
            if (!f1.isDirectory() && f2.isDirectory()) return 1;

            switch (sortOrder) {
                case 0:
                    return f1.getName().compareToIgnoreCase(f2.getName());
                case 1:
                    return f2.getName().compareToIgnoreCase(f1.getName());
                case 2:
                    return Long.compare(f1.lastModified(), f2.lastModified());
                case 3:
                    return Long.compare(f2.lastModified(), f1.lastModified());
                case 4:
                    if (f1.isDirectory() || f2.isDirectory())
                        return f1.isDirectory() == f2.isDirectory() ? 0 : (f1.isDirectory() ? 1 : -1);
                    return Long.compare(f1.length(), f2.length());
                case 5:
                    if (f1.isDirectory() || f2.isDirectory())
                        return f1.isDirectory() == f2.isDirectory() ? 0 : (f1.isDirectory() ? 1 : -1);
                    return Long.compare(f2.length(), f1.length());
                default:
                    return f1.getName().compareToIgnoreCase(f2.getName());
            }
        });
    }

    public static List<File> searchRecursively(File dir, String query) {
        List<File> results = new ArrayList<>();
        if (dir == null || !dir.exists()) return results;

        File[] files = dir.listFiles();
        if (files == null) return results;

        for (File file : files) {
            if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(file);
            }
            if (file.isDirectory()) {
                results.addAll(searchRecursively(file, query));
            }
        }

        return results;
    }

    public interface FileListCallback {
        void onFilesListed(List<File> files);
    }
}
