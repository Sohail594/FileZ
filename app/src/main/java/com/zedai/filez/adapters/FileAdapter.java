package com.zedai.filez.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.format.Formatter;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zedai.filez.R;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.FileViewHolder> {

    private final List<File> selectedFiles = new ArrayList<>();
    private final OnFileClickListener listener;
    private List<File> fileList;
    private boolean isSelectionMode = false;

    public FileAdapter(List<File> fileList, OnFileClickListener listener) {
        this.fileList = fileList;
        this.listener = listener;
    }

    @ColorInt
    private static int getThemeColor(Context context, @AttrRes int attr) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attr, typedValue, true);
        return typedValue.data;
    }

    @ColorInt
    private static int applyAlpha(@ColorInt int color, float alpha) {
        return Color.argb(
                (int) (Color.alpha(color) * alpha),
                Color.red(color),
                Color.green(color),
                Color.blue(color)
        );
    }

    @NonNull
    @Override
    public FileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_file, parent, false);
        return new FileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FileViewHolder holder, int position) {
        File file = fileList.get(position);
        Context context = holder.itemView.getContext();

        holder.fileName.setText(file.getName());
        holder.fileDetails.setText(getFileDetails(context, file));

        holder.itemView.setOnClickListener(v -> {
            if (isSelectionMode) {
                toggleSelection(file);
            } else {
                listener.onFileClick(file);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (!isSelectionMode) {
                isSelectionMode = true;
                listener.onFileLongClick(file);
            }
            toggleSelection(file);
            return true;
        });

        int backgroundColor = selectedFiles.contains(file)
                ? getThemeColor(holder.itemView.getContext(), R.attr.colorSelectedBackground)
                : 0x00000000;
        holder.itemView.setBackgroundColor(backgroundColor);

        setFileIcon(holder.fileIcon, file);
    }

    @Override
    public int getItemCount() {
        return fileList.size();
    }

    public void toggleSelection(File file) {
        if (selectedFiles.contains(file)) {
            selectedFiles.remove(file);
        } else {
            selectedFiles.add(file);
        }

        isSelectionMode = !selectedFiles.isEmpty();
        notifyDataSetChanged();
        listener.onSelectionChanged(selectedFiles, isSelectionMode);
    }

    public void selectAllHandler() {
        if (new HashSet<>(selectedFiles).containsAll(fileList) && selectedFiles.size() == fileList.size()) {
            clearSelection();
        } else {
            selectAll();
        }
    }

    public void selectAll() {
        selectedFiles.clear();
        selectedFiles.addAll(fileList);
        isSelectionMode = true;
        notifyDataSetChanged();
        listener.onSelectionChanged(selectedFiles, true);
    }

    public void clearSelection() {
        selectedFiles.clear();
        isSelectionMode = false;
        notifyDataSetChanged();
        listener.onSelectionChanged(selectedFiles, false);
    }

    public void updateFiles(List<File> newFiles) {
        this.fileList = newFiles;
        notifyDataSetChanged();
    }

    private String getFileDetails(Context context, File file) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String modified = sdf.format(new Date(file.lastModified()));

        if (file.isDirectory()) {
            File[] contents = file.listFiles();
            int count = (contents != null) ? contents.length : 0;
            return count + " items • " + modified;
        } else {
            String size = Formatter.formatShortFileSize(context, file.length());
            return size + " • " + modified;
        }
    }

    private void setFileIcon(ImageView iconView, File file) {
        String name = file.getName().toLowerCase();
        int iconRes;

        if (file.isDirectory()) {
            iconRes = R.drawable.ic_folder;
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif")) {
            iconRes = R.drawable.ic_image;
        } else if (name.endsWith(".mp4") || name.endsWith(".mkv") || name.endsWith(".avi")) {
            iconRes = R.drawable.ic_video;
        } else if (name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".ogg")) {
            iconRes = R.drawable.ic_audio;
        } else if (name.endsWith(".apk")) {
            iconRes = R.drawable.ic_apk;
        } else {
            iconRes = R.drawable.ic_file;
        }

        iconView.setImageResource(iconRes);
    }

    public List<File> getSelectedFiles() {
        return new ArrayList<>(selectedFiles);
    }

    public interface OnFileClickListener {
        void onFileClick(File file);

        void onFileLongClick(File file);

        void onSelectionChanged(List<File> selectedFiles, boolean selectionMode);
    }

    static class FileViewHolder extends RecyclerView.ViewHolder {
        TextView fileName, fileDetails;
        ImageView fileIcon;

        public FileViewHolder(@NonNull View itemView) {
            super(itemView);
            fileName = itemView.findViewById(R.id.fileName);
            fileDetails = itemView.findViewById(R.id.fileSubtitle);
            fileIcon = itemView.findViewById(R.id.fileIcon);
        }
    }
}
