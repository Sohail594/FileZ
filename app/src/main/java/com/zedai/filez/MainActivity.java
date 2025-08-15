package com.zedai.filez;

import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.zedai.filez.fragments.CategoryFragment;
import com.zedai.filez.fragments.HomeFragment;
import com.zedai.filez.fragments.InternalStorageFragment;
import com.zedai.filez.fragments.SearchResultsFragment;
import com.zedai.filez.managers.FileClipboardManager;
import com.zedai.filez.model.SearchResult;
import com.zedai.filez.utils.FileUtils;
import com.zedai.filez.utils.PermissionUtils;

import java.io.File;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int STORAGE_PERMISSION_REQUEST_CODE = 1001;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar mainToolbar;
    private ActionBarDrawerToggle drawerToggle;
    private int currentMenuResId = 0;

    public void showDrawerIcon() {
        if (drawerToggle != null) {
            drawerToggle.setDrawerIndicatorEnabled(true); // Enable hamburger
            drawerToggle.syncState(); // Sync state
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        checkStoragePermissionAndProceed();

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        mainToolbar = findViewById(R.id.topAppBar);

        // Setup Toolbar as ActionBar
        setSupportActionBar(mainToolbar);

        setToolbarMenu(R.menu.main_menu); // Ensure search icon is always present

        // Enable hamburger toggle
        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, mainToolbar, R.string.drawer_open, R.string.drawer_close);

        // Sync drawer icon with toolbar
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState(); // <== THIS shows the hamburger icon

        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (current instanceof HomeFragment) {
                navigationView.setCheckedItem(R.id.nav_home);
            } else if (current instanceof InternalStorageFragment) {
                navigationView.setCheckedItem(R.id.nav_internal);
            } else if (current instanceof CategoryFragment) {
                String title = ((CategoryFragment) current).getTitle(); // You may need to add getTitle() in CategoryFragment
                switch (title) {
                    case "Images":
                        navigationView.setCheckedItem(R.id.nav_images);
                        break;
                    case "Videos":
                        navigationView.setCheckedItem(R.id.nav_videos);
                        break;
                    case "Audio":
                        navigationView.setCheckedItem(R.id.nav_audio);
                        break;
                    case "Documents":
                        navigationView.setCheckedItem(R.id.nav_documents);
                        break;
                    case "Downloads":
                        navigationView.setCheckedItem(R.id.nav_downloads);
                        break;
                    case "Archives":
                        navigationView.setCheckedItem(R.id.nav_archives);
                        break;
                    case "APKs":
                        navigationView.setCheckedItem(R.id.nav_apks);
                        break;
                    case "Recent":
                        navigationView.setCheckedItem(R.id.nav_recent);
                        break;
                }
            }
        });


        // Drawer menu item click handling
        navigationView.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawers();

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment(), false);
                setToolbarTitle("Home");
            } else if (id == R.id.nav_internal) {
                loadFragment(new InternalStorageFragment(), true);
                setToolbarTitle("Internal Storage");
            } else if (id == R.id.nav_images || id == R.id.nav_audio || id == R.id.nav_videos || id == R.id.nav_documents || id == R.id.nav_downloads || id == R.id.nav_archives || id == R.id.nav_apks || id == R.id.nav_recent) {
                String category = item.getTitle().toString();
                loadCategoryFragment(category);
                setToolbarTitle(category);
            } else if (id == R.id.nav_search) {
                MenuItem searchItem = mainToolbar.getMenu().findItem(R.id.action_search);
                if (searchItem != null) {
                    searchItem.expandActionView(); // Show SearchView programmatically
                    SearchView searchView = (SearchView) searchItem.getActionView();
                    searchView.requestFocus(); // Optional: focus keyboard
                }
            }

            return true;
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), false
            );
            navigationView.setCheckedItem(R.id.nav_home);
        }
    }

    private void checkStoragePermissionAndProceed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!PermissionUtils.hasManageAllFilesPermission()) {
                PermissionUtils.showManageAllFilesPermissionDialog(this);
            }
        }
    }

    private void loadFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment);

        if (addToBackStack) {
            transaction.addToBackStack(null);
        }

        transaction.commit();
    }

    private void loadCategoryFragment(String type) {
        Fragment categoryFragment = CategoryFragment.newInstance(type, type);
        loadFragment(categoryFragment, true);
    }

    public void setToolbarTitle(String title) {
        if (mainToolbar != null) {
            mainToolbar.setTitle(title);
        }
    }

    public void setToolbarMenu(int menuResId) {
        if (this.currentMenuResId != menuResId) {
            this.currentMenuResId = menuResId;
            invalidateOptionsMenu();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (currentMenuResId != 0) {
            getMenuInflater().inflate(currentMenuResId, menu);

            MenuItem searchItem = menu.findItem(R.id.action_search);
            SearchView searchView = (SearchView) searchItem.getActionView();

            searchView.setQueryHint("Search...");
            EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);

            searchEditText.setHintTextColor(FileUtils.getThemeColor(this, com.google.android.material.R.attr.colorOnPrimary));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    handleSearchQuery(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }
            });

            searchView.setOnCloseListener(() -> {
                Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                if (currentFragment instanceof InternalStorageFragment) {
                    ((InternalStorageFragment) currentFragment).reloadFiles();
                } else if (currentFragment instanceof CategoryFragment) {
                    ((CategoryFragment) currentFragment).reloadFiles();
                }
                return false;
            });


            return true;
        }
        return false;
    }


    private void handleSearchQuery(String query) {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);

        SearchResultsFragment searchFragment = new SearchResultsFragment();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, searchFragment)
                .addToBackStack(null)
                .commit();

        // Give it a moment to attach and initialize
        getSupportFragmentManager().executePendingTransactions();

        if (currentFragment instanceof CategoryFragment) {
            List<SearchResult> results = ((CategoryFragment) currentFragment).getMatchingResults(query);
            searchFragment.updateResults(results);
        } else {
            File searchRoot = null;

            if (currentFragment instanceof HomeFragment) {
                searchRoot = Environment.getExternalStorageDirectory();
            } else if (currentFragment instanceof InternalStorageFragment) {
                searchRoot = ((InternalStorageFragment) currentFragment).getCurrentDirectory();
            }

            if (searchRoot == null || !searchRoot.exists()) return;

            File finalSearchRoot = searchRoot;

            new Thread(() -> {
                List<SearchResult> results = FileUtils.searchFilesRecursively(finalSearchRoot, query);

                runOnUiThread(() -> {
                    searchFragment.updateResults(results);
                });
            }).start();
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(@NonNull Menu menu) {
        MenuItem pasteItem = menu.findItem(R.id.action_paste);

        if (pasteItem != null) {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof InternalStorageFragment) {
                FileClipboardManager clipboard = ((InternalStorageFragment) currentFragment).getFileClipboardManager();
                if (clipboard != null) {
                    pasteItem.setVisible(clipboard.hasItemsToPaste());
                } else {
                    pasteItem.setVisible(false);
                }
            } else {
                pasteItem.setVisible(false);
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (currentFragment != null && currentFragment.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
