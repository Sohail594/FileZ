package com.zedai.filez.managers;

import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.view.ActionMode;
import androidx.fragment.app.FragmentActivity;

import com.zedai.filez.MainActivity;
import com.zedai.filez.R;
import com.zedai.filez.model.ClipboardAction;

import java.io.File;
import java.util.List;

public class ActionModeManager {

    private ActionMode actionMode;
    private int actionMenuResId = R.menu.action_mode_menu; // default
    private FragmentActivity activity;
    private ActionModeCallbacks callbacks;
    private ActionMode.Callback actionModeCallback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            mode.getMenuInflater().inflate(actionMenuResId, menu);
            callbacks.onActionModeCreated(mode); // Notify fragment that ActionMode is created
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {

            MenuItem renameItem = menu.findItem(R.id.action_rename);
            if (renameItem != null) {
                renameItem.setVisible(callbacks.getSelectedFiles().size() == 1);
            }
            return true;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            int id = item.getItemId();
            if (id == R.id.action_copy || id == R.id.action_move) {
                ClipboardAction action = (id == R.id.action_copy) ? ClipboardAction.COPY : ClipboardAction.MOVE;
                callbacks.onCopyMoveAction(callbacks.getSelectedFiles(), action);
                mode.finish();
                return true;
            } else if (id == R.id.action_delete) {
                callbacks.onDeleteAction();
                mode.finish();
                return true;
            } else if (id == R.id.action_select_all) {
                callbacks.onSelectAllAction();
                return true;
            } else if (id == R.id.action_rename) {
                if (callbacks.getSelectedFiles().size() == 1) {
                    callbacks.onRenameAction(callbacks.getSelectedFiles().get(0));
                }
                mode.finish();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            callbacks.onActionModeDestroyed(); // Notify fragment that ActionMode is destroyed
        }
    };

    public ActionModeManager(FragmentActivity activity, ActionModeCallbacks callbacks) {
        this.activity = activity;
        this.callbacks = callbacks;
    }

    public void startActionMode(MainActivity mainActivity, int menuResId) {
        if (actionMode == null) {
            this.actionMenuResId = menuResId;
            actionMode = mainActivity.startSupportActionMode(actionModeCallback);
        }
        if (actionMode != null) {
            callbacks.onActionModeCreated(actionMode); // Notify fragment
        }
    }

    public void onSelectionChanged(List<File> selected, boolean selectionMode) {
        if (selectionMode && actionMode == null) {
            // This case should ideally be handled by onFileLongClick
            // startActionMode((MainActivity) activity);
        }
        if (actionMode != null) {
            if (selected.isEmpty()) {
                actionMode.finish();
            } else {
                actionMode.setTitle(selected.size() + " selected");
                actionMode.invalidate(); // To update menu items like rename visibility
            }
        }
    }

    public interface ActionModeCallbacks {
        List<File> getSelectedFiles();

        void onCopyMoveAction(List<File> files, ClipboardAction action);

        void onDeleteAction();

        void onSelectAllAction();

        void onRenameAction(File file);

        void onActionModeDestroyed();

        void onActionModeCreated(ActionMode mode);
    }
}