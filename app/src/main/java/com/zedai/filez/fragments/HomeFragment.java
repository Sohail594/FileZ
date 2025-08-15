package com.zedai.filez.fragments;

import android.app.usage.StorageStatsManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Environment;
import android.os.storage.StorageManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zedai.filez.MainActivity;
import com.zedai.filez.R;
import com.zedai.filez.adapters.CategoryAdapter;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class HomeFragment extends Fragment {

    private TextView usedText, freeText, totalText;
    private ProgressBar storageProgressBar;
    private RecyclerView categoryRecyclerView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        usedText = view.findViewById(R.id.storageUsedText);
        freeText = view.findViewById(R.id.storageFreeText);
        totalText = view.findViewById(R.id.storageTotalText);
        storageProgressBar = view.findViewById(R.id.storageProgressBar);
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView);

        setupStorageInfo();
        setupCategoryCards();

        return view;
    }

    private void setupStorageInfo() {
        StorageStatsManager storageStatsManager = (StorageStatsManager) getContext().getSystemService(Context.STORAGE_STATS_SERVICE);

        UUID uuid = StorageManager.UUID_DEFAULT;
        try {
            long total = storageStatsManager.getTotalBytes(uuid);
            long free = storageStatsManager.getFreeBytes(uuid);
            long used = total - free;
            usedText.setText("Used: " + formatSize(used));
            freeText.setText("Free: " + formatSize(free));
            totalText.setText("Total: " + formatSize(total));

            int percentUsed = (int) ((double) used / total * 100);
            storageProgressBar.setProgress(percentUsed);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String formatSize(long bytes) {
        Log.w("Storage", "" + bytes);
        long kb = bytes / 1000;
        long mb = kb / 1000;
        long gb = mb / 1000;
        if (gb > 0) return gb + " GB";
        if (mb > 0) return mb + " MB";
        return kb + " KB";
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.setToolbarTitle("FileZ");
            mainActivity.setToolbarMenu(R.menu.main_menu);

            // ✅ Show hamburger menu (☰)
            mainActivity.showDrawerIcon();
        }
    }


    private void setupCategoryCards() {
        List<CategoryAdapter.CategoryItem> categories = Arrays.asList(
                new CategoryAdapter.CategoryItem(R.drawable.ic_download, "Downloads", "Downloads"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_documents, "Documents", "Documents"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_pictures, "Images", "Images"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_music, "Audio", "Audio"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_video, "Videos", "Videos"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_apk, "APKs", "APKs"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_archive, "Archives", "Archives"),
                new CategoryAdapter.CategoryItem(R.drawable.ic_recent, "Recent", "Recent"));

        CategoryAdapter adapter = new CategoryAdapter(categories, item -> {
            // Launch CategoryFragment using media type
            CategoryFragment fragment = CategoryFragment.newInstance(item.label, item.mediaType);
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        categoryRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        categoryRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        CardView internalStorageCard = view.findViewById(R.id.cardInternal);
        internalStorageCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new InternalStorageFragment())
                    .addToBackStack(null).commit();
        });
        super.onViewCreated(view, savedInstanceState);
    }

    public void filterFiles(String query) {
        File root = Environment.getExternalStorageDirectory();
        List<File> results = com.zedai.filez.utils.FileLister.searchRecursively(root, query);

        if (results.isEmpty()) {
            Toast.makeText(requireContext(), "No matching files found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show result list in a simple dialog for now
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < Math.min(results.size(), 20); i++) {
            builder.append(results.get(i).getAbsolutePath()).append("\n");
        }

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Search Results")
                .setMessage(builder.toString())
                .setPositiveButton("OK", null)
                .show();
    }

}
