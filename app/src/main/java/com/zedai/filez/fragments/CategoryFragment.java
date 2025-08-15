package com.zedai.filez.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.view.ActionMode;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.zedai.filez.MainActivity;
import com.zedai.filez.R;
import com.zedai.filez.adapters.FileAdapter;
import com.zedai.filez.managers.ActionModeManager;
import com.zedai.filez.managers.DialogManager;
import com.zedai.filez.model.ClipboardAction;
import com.zedai.filez.model.SearchResult;
import com.zedai.filez.utils.FileOpener;
import com.zedai.filez.utils.MediaStoreUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CategoryFragment extends Fragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_TYPE = "type";

    private String title;
    private String mediaType;

    private RecyclerView recyclerView;
    private TextView emptyText;
    private ProgressBar progressBar;

    private FileAdapter fileAdapter;
    private DialogManager dialogManager;
    private ActionModeManager actionModeManager;
    private ActionMode actionMode;

    private List<File> allMediaFiles = new ArrayList<>();
    private List<File> selectedFiles = new ArrayList<>();

    public static CategoryFragment newInstance(String title, String mediaType) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_TYPE, mediaType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            title = getArguments().getString(ARG_TITLE);
            mediaType = getArguments().getString(ARG_TYPE);
            Log.e("CategoryFragment", "Media Type: " + mediaType);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.categoryRecyclerView);
        emptyText = view.findViewById(R.id.emptyText);
        progressBar = view.findViewById(R.id.storageProgressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        dialogManager = new DialogManager(requireContext());

        setupActionModeManager();
        loadMediaFilesAsync();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.setToolbarTitle(title);
            mainActivity.setToolbarMenu(R.menu.main_menu);
        }
    }

    private void setupActionModeManager() {
        actionModeManager = new ActionModeManager(requireActivity(), new ActionModeManager.ActionModeCallbacks() {
            @Override
            public List<File> getSelectedFiles() {
                return selectedFiles;
            }

            @Override
            public void onCopyMoveAction(List<File> files, ClipboardAction action) {
            }

            @Override
            public void onDeleteAction() {
                List<File> filesToDelete = fileAdapter.getSelectedFiles();
                dialogManager.showDeleteConfirmationDialog(filesToDelete, (success, message) -> {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    if (success) {
                        fileAdapter.clearSelection();
                        loadMediaFilesAsync();
                    }
                });
            }

            @Override
            public void onSelectAllAction() {
                fileAdapter.selectAllHandler();
            }

            @Override
            public void onRenameAction(File file) {
                dialogManager.showRenameDialog(file, (originalFile, newFile, success, message) -> {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    if (success) {
                        loadMediaFilesAsync();
                    }
                });
            }

            @Override
            public void onActionModeCreated(ActionMode mode) {
                actionMode = mode;
            }

            @Override
            public void onActionModeDestroyed() {
                actionMode = null;
                fileAdapter.clearSelection();
            }
        });
    }

    private void loadMediaFilesAsync() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyText.setVisibility(View.GONE);

        new Thread(() -> {
            List<File> files = new ArrayList<>();
            switch (mediaType) {
                case "Images":
                    files = MediaStoreUtils.getImageFiles(requireContext());
                    break;
                case "Videos":
                    files = MediaStoreUtils.getVideoFiles(requireContext());
                    break;
                case "Audio":
                    files = MediaStoreUtils.getAudioFiles(requireContext());
                    break;
                case "Documents":
                    files = MediaStoreUtils.getDocumentFiles(requireContext());
                    break;
                case "Downloads":
                    files = MediaStoreUtils.getDownloadFiles(requireContext());
                    break;
                case "APKs":
                    files = MediaStoreUtils.getApkFiles(requireContext());
                    break;
                case "Archives":
                    files = MediaStoreUtils.getArchiveFiles(requireContext());
                    break;
                case "Recent":
                    files = MediaStoreUtils.getRecentFiles(requireContext());
                    break;
            }

            List<File> finalFiles = files;
            requireActivity().runOnUiThread(() -> {
                allMediaFiles = finalFiles;
                populateRecyclerView(finalFiles);
            });
        }).start();
    }

    private void populateRecyclerView(List<File> fileList) {
        progressBar.setVisibility(View.GONE);

        if (fileList.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        fileAdapter = new FileAdapter(fileList, new FileAdapter.OnFileClickListener() {
            @Override
            public void onFileClick(File file) {
                FileOpener.openFile(getContext(), file);
            }

            @Override
            public void onFileLongClick(File file) {
                if (actionMode == null) {
                    actionModeManager.startActionMode((MainActivity) requireActivity(), R.menu.category_menu_action);
                }
            }

            @Override
            public void onSelectionChanged(List<File> selected, boolean selectionMode) {
                selectedFiles = selected;
                actionModeManager.onSelectionChanged(selected, selectionMode);
            }
        });

        recyclerView.setAdapter(fileAdapter);
    }

    public void filterFiles(String query) {
        if (allMediaFiles == null || query == null) return;

        List<File> filtered = new ArrayList<>();
        for (File file : allMediaFiles) {
            if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(file);
            }
        }

        if (fileAdapter != null) {
            fileAdapter.updateFiles(filtered);
            fileAdapter.clearSelection();
        }

        emptyText.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    public void reloadFiles() {
        if (allMediaFiles != null && fileAdapter != null) {
            fileAdapter.updateFiles(allMediaFiles);
            fileAdapter.clearSelection();

            emptyText.setVisibility(allMediaFiles.isEmpty() ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(allMediaFiles.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    public List<SearchResult> getMatchingResults(String query) {
        List<SearchResult> matches = new ArrayList<>();
        for (File file : allMediaFiles) {
            if (file.getName().toLowerCase().contains(query.toLowerCase())) {
                String location = file.getParent();
                matches.add(new SearchResult(file, location));
            }
        }
        return matches;
    }

    public String getTitle() {
        return title;
    }
}
