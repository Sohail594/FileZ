package com.zedai.filez.utils;

import android.webkit.MimeTypeMap;

import java.io.File;

public class FileMimeTypeUtils {

    /**
     * Determines the MIME type of a file based on its extension.
     *
     * @param file The file.
     * @return The MIME type string, or "*&#47;*" if unknown.
     */
    public static String getMimeType(File file) {
        String extension = MimeTypeMap.getFileExtensionFromUrl(file.getName());
        if (extension != null && !extension.isEmpty()) {
            String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
            if (mimeType != null) {
                return mimeType;
            }
        }
        return "*/*"; // fallback if extension is unknown or MIME type not found
    }
}