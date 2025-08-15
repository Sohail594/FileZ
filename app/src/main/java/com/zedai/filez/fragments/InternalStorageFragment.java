package com.zedai.filez.fragments;

import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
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
import com.zedai.filez.dialogs.InternalFabController;
import com.zedai.filez.dialogs.SortDialog;
import com.zedai.filez.managers.ActionModeManager;
import com.zedai.filez.managers.DialogManager;
import com.zedai.filez.managers.FileClipboardManager;
import com.zedai.filez.model.ClipboardAction;
import com.zedai.filez.utils.FileLister;
import com.zedai.filez.utils.FileOpener;
import com.zedai.filez.utils.InternalNavigator;
import com.zedai.filez.utils.InternalToolbarUpdater;
import com.zedai.filez.utils.PermissionUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class InternalStorageFragment extends Fragment {

    private static final int SORT_BY_NAME_ASC = 0;
    private List<File> selectedFiles = new ArrayList<>();
    private List<File> fileList;
    private RecyclerView recyclerView;
    private File currentDirectory;
    private TextView pathTextView;
    private TextView emptyText;
    private ActionMode actionMode;
    private FileAdapter fileAdapter;
    private ActionModeManager actionModeManager;
    private FileClipboardManager fileClipboardManager;
    private InternalNavigator navigator;
    private InternalFabController fabController;
    private int currentSortOrder = SORT_BY_NAME_ASC;
    private boolean showHiddenFiles = false;
    private DialogManager dialogManager;

    public File getCurrentDirectory() {
        return currentDirectory;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_internal_storage, container, false);
        dialogManager = new DialogManager(requireContext());

        setupViews(view);
        setupFab(view);
        setupClipboardManager();
        setupActionMode();
        setupNavigation();
        checkAndLoadFiles();

        return view;
    }

    private void setupViews(View view) {
        pathTextView = view.findViewById(R.id.pathTextView);
        recyclerView = view.findViewById(R.id.fileRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        emptyText = view.findViewById(R.id.emptyText);
    }

    private void setupFab(View view) {
        fabController = new InternalFabController(view, requireContext(), (createdItem, success, message) -> {
            if (success) {
                listFilesFromStorage(currentDirectory);
            }
        });
    }

    private void setupClipboardManager() {
        fileClipboardManager = new FileClipboardManager(requireContext(), new FileClipboardManager.OnClipboardActionListener() {
            @Override
            public void onPasteComplete(boolean success, String message) {
                listFilesFromStorage(currentDirectory);
                requireActivity().invalidateOptionsMenu();
            }

            @Override
            public void onClipboardStateChanged(boolean hasItems) {
                requireActivity().invalidateOptionsMenu();
            }
        });
    }

    private void setupActionMode() {
        actionModeManager = new ActionModeManager(requireActivity(), new ActionModeManager.ActionModeCallbacks() {
            @Override
            public List<File> getSelectedFiles() {
                return selectedFiles;
            }

            @Override
            public void onCopyMoveAction(List<File> files, ClipboardAction action) {
                fileClipboardManager.setClipboard(files, action);
            }

            @Override
            public void onDeleteAction() {
                List<File> filesToDelete = fileAdapter.getSelectedFiles();

                dialogManager.showDeleteConfirmationDialog(filesToDelete, (success, message) -> {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    if (success) {
                        fileAdapter.clearSelection();
                        listFilesFromStorage(currentDirectory); // Refresh UI
                    }
                });
            }

            @Override
            public void onSelectAllAction() {
                fileAdapter.selectAllHandler();
            }

            @Override
            public void onRenameAction(File file) {
                dialogManager.showRenameDialog(file, new DialogManager.OnRenameListener() {
                    @Override
                    public void onRenameComplete(File originalFile, File newFile, boolean success, String message) {
                        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                        if (success) {
                            listFilesFromStorage(currentDirectory); // Refresh the list after rename
                        }
                    }
                });
            }

            @Override
            public void onActionModeDestroyed() {
                actionMode = null;
                fileAdapter.clearSelection();
                fabController.getMainFab().setVisibility(View.VISIBLE);
                requireActivity().invalidateOptionsMenu();
            }

            @Override
            public void onActionModeCreated(ActionMode mode) {
                actionMode = mode;
                fabController.getMainFab().setVisibility(View.GONE);
            }
        });
    }

    private void setupNavigation() {
        navigator = new InternalNavigator(this, new InternalNavigator.DirectoryCallback() {
            @Override
            public void onNavigateTo(File directory) {
                listFilesFromStorage(directory);
            }

            @Override
            public void onExit() {
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            }
        });
        navigator.setupBackPressedHandler(getViewLifecycleOwner());
    }

    private void checkAndLoadFiles() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!PermissionUtils.hasManageAllFilesPermission()) {
                PermissionUtils.showManageAllFilesPermissionDialog(requireActivity());
            } else {
                listFilesFromStorage(Environment.getExternalStorageDirectory());
            }

        } else {
            listFilesFromStorage(Environment.getExternalStorageDirectory());
        }
    }

    private void listFilesFromStorage(File directory) {
        currentDirectory = directory;
        navigator.setCurrentDirectory(directory);
        fabController.setCurrentDirectory(directory);

        InternalToolbarUpdater.update((MainActivity) getActivity(), currentDirectory, pathTextView);

        FileLister.listFiles(directory, showHiddenFiles, currentSortOrder, files -> {
            fileList = files;

            if (fileList.isEmpty()) {
                emptyText.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyText.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                if (fileAdapter == null) {
                    fileAdapter = new FileAdapter(fileList, new FileAdapter.OnFileClickListener() {
                        @Override
                        public void onFileClick(File file) {
                            if (file.isDirectory()) {
                                listFilesFromStorage(file);
                            } else {
                                FileOpener.openFile(requireContext(), file);
                            }
                        }

                        @Override
                        public void onFileLongClick(File file) {
                            if (actionMode == null) {
                                actionModeManager.startActionMode((MainActivity) requireActivity(), R.menu.action_mode_menu);
                            }
                        }

                        @Override
                        public void onSelectionChanged(List<File> selected, boolean selectionMode) {
                            selectedFiles = selected;
                            actionModeManager.onSelectionChanged(selected, selectionMode);
                        }
                    });
                    recyclerView.setAdapter(fileAdapter);
                } else {
                    fileAdapter.updateFiles(fileList);
                    fileAdapter.clearSelection();
                    recyclerView.setAdapter(fileAdapter);
                }
            }
        });
    }

    private void showSortOptionsDialog() {
        SortDialog.showSortOptionsDialog(requireContext(), currentSortOrder, showHiddenFiles,
                (newSortOrder, newShowHiddenFiles) -> {
                    currentSortOrder = newSortOrder;
                    showHiddenFiles = newShowHiddenFiles;
                    listFilesFromStorage(currentDirectory);
                });
    }

    public FileClipboardManager getFileClipboardManager() {
        return fileClipboardManager;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.setToolbarTitle("Internal Storage");
            mainActivity.setToolbarMenu(R.menu.file_actions);

            InternalToolbarUpdater.update(mainActivity, currentDirectory, pathTextView);
            requireActivity().invalidateOptionsMenu();
        }
        listFilesFromStorage(currentDirectory);
        reloadFiles();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (actionMode != null) {
            actionMode.finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_select_all) {
            if (fileAdapter != null) {
                fileAdapter.selectAllHandler();
            }
            return true;
        } else if (id == R.id.action_paste) {
            fileClipboardManager.paste(currentDirectory);
            return true;
        } else if (id == R.id.action_sort) {
            showSortOptionsDialog();
            return true;
        }
        return false;
    }

    public void reloadFiles() {
        if (currentDirectory != null && currentDirectory.exists()) {
            Log.wtf("InternalStorage", "Reloading from " + currentDirectory.getAbsolutePath());
            listFilesFromStorage(currentDirectory);
        } else {
            Log.wtf("InternalStorage", "Invalid directory: " + currentDirectory);
        }
    }
}