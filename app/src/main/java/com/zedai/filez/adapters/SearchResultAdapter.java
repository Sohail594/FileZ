package com.zedai.filez.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zedai.filez.R;
import com.zedai.filez.model.SearchResult;
import com.zedai.filez.utils.FileOpener;

import java.io.File;
import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.ViewHolder> {

    private final List<SearchResult> results;
    private final Context context;

    public SearchResultAdapter(List<SearchResult> results, Context context) {
        this.results = results;
        this.context = context;
    }

    @NonNull
    @Override
    public SearchResultAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_search_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SearchResult item = results.get(position);
        holder.nameText.setText(item.file.getName());
        holder.locationText.setText(item.location);
        holder.fileIcon.setImageResource(getFileIcon(item.file));
        holder.itemView.setOnClickListener(v -> FileOpener.openFile(context, item.file));
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    private int getFileIcon(File file) {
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

        return iconRes;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, locationText;
        ImageView fileIcon;

        public ViewHolder(View view) {
            super(view);
            nameText = view.findViewById(R.id.resultName);
            locationText = view.findViewById(R.id.resultLocation);
            fileIcon = view.findViewById(R.id.fileIcon);
        }
    }

}
