package com.zedai.filez.utils;

import static android.graphics.Typeface.BOLD;

import android.content.Context;
import android.os.Environment;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;

import androidx.core.content.ContextCompat;

import com.zedai.filez.R;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PathUtils {

    /**
     * Generates a styled breadcrumb path for display in a TextView,
     * highlighting only the current directory.
     *
     * @param context   The application context, used for color resource.
     * @param directory The current File directory to build the path from.
     * @return A SpannableString with the styled path.
     */
    public static SpannableString getStyledPathText(Context context, File directory) {
        File externalStorage = Environment.getExternalStorageDirectory();
        StringBuilder rawStringBuilder = new StringBuilder();
        List<String> pathSegmentsForHighlighting = new ArrayList<>();
        int highlightStart = -1;
        int highlightEnd = -1;

        // Always start the path with the Home emoji
        rawStringBuilder.append("\u2302");

        if (directory.equals(externalStorage)) {
            // If the current directory IS the root, highlight the Home emoji itself
            highlightStart = 0;
            highlightEnd = rawStringBuilder.length();
        } else {
            String internalStoragePath = externalStorage.getAbsolutePath();
            String currentAbsolutePath = directory.getAbsolutePath();

            if (currentAbsolutePath.startsWith(internalStoragePath)) {
                // This is a sub-directory of internal storage
                String relativePath = currentAbsolutePath.substring(internalStoragePath.length());
                if (relativePath.startsWith("/")) {
                    relativePath = relativePath.substring(1); // Remove leading slash
                }

                if (!relativePath.isEmpty()) {
                    String[] segmentsArray = relativePath.split("/");
                    for (String segment : segmentsArray) {
                        if (!segment.isEmpty()) {
                            pathSegmentsForHighlighting.add(segment);
                        }
                    }
                }
            } else {
                // Fallback for paths not directly under internal storage (less common for a file manager)
                // In this case, the directory's own name is the "current" part.
                pathSegmentsForHighlighting.add(directory.getName().isEmpty() ? "/" : directory.getName());
            }
        }

        // Append the path segments to the StringBuilder, and calculate highlight positions for the LAST segment.
        for (int i = 0; i < pathSegmentsForHighlighting.size(); i++) {
            rawStringBuilder.append(" > "); // Add separator before each segment
            if (i == pathSegmentsForHighlighting.size() - 1) { // This is the last segment (current directory)
                highlightStart = rawStringBuilder.length(); // Mark start of the name for highlighting
            }
            rawStringBuilder.append(pathSegmentsForHighlighting.get(i)); // Append the segment name
            if (i == pathSegmentsForHighlighting.size() - 1) {
                highlightEnd = rawStringBuilder.length(); // Mark end of the name for highlighting
            }
        }

        SpannableString styledText = new SpannableString(rawStringBuilder.toString());

        // Apply highlighting (bold and color)
        if (highlightStart != -1 && highlightEnd != -1 && highlightEnd > highlightStart) {
            styledText.setSpan(new StyleSpan(BOLD), highlightStart, highlightEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            int highlightColor = ContextCompat.getColor(context, R.color.colorPrimary);
            styledText.setSpan(new ForegroundColorSpan(highlightColor), highlightStart, highlightEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        return styledText;
    }
}