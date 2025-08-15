package com.zedai.filez.utils;

import android.view.View;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class FabMenuAnimator {

    private FloatingActionButton mainFab;
    private FloatingActionButton createFolderFab;
    private FloatingActionButton createFileFab;

    private boolean isFabMenuOpen = false;
    private long animationDuration = 200;

    public FabMenuAnimator(FloatingActionButton mainFab, FloatingActionButton createFolderFab, FloatingActionButton createFileFab) {
        this.mainFab = mainFab;
        this.createFolderFab = createFolderFab;
        this.createFileFab = createFileFab;

        // Initially hide the sub FABs
        this.createFolderFab.setVisibility(View.GONE);
        this.createFileFab.setVisibility(View.GONE);
    }

    public void toggleFabMenu() {
        if (isFabMenuOpen) {
            animateFab(createFolderFab, false, 0);
            animateFab(createFileFab, false, 0);
            rotateMainFab(false);
        } else {
            animateFab(createFolderFab, true, 13f);
            animateFab(createFileFab, true, 25f);
            rotateMainFab(true);
        }
        isFabMenuOpen = !isFabMenuOpen;
    }

    private void rotateMainFab(boolean open) {
        mainFab.animate().rotation(open ? 45f : 0f).setDuration(animationDuration).start();
    }

    private void animateFab(FloatingActionButton fab, boolean show, float translationY) {
        if (show) {
            fab.setVisibility(View.VISIBLE);
            fab.animate().translationY(-translationY).alpha(1f).setDuration(animationDuration).start();
        } else {
            fab.animate().translationY(0).alpha(0f).setDuration(animationDuration).withEndAction(() -> fab.setVisibility(View.GONE)).start();
        }
    }

    public FloatingActionButton getMainFab() {
        return mainFab;
    }

    public FloatingActionButton getCreateFolderFab() {
        return createFolderFab;
    }

    public FloatingActionButton getCreateFileFab() {
        return createFileFab;
    }
}