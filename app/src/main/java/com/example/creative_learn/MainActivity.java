package com.example.creative_learn;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.example.creative_learn.database.DatabaseHelper;
import com.example.creative_learn.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;
    private DrawerLayout drawerLayout;
    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;
    private MenuItem searchMenuItem;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database and session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup DrawerLayout
        drawerLayout = findViewById(R.id.drawer_layout);
        // Initialize Navigation View
        NavigationView navigationView = findViewById(R.id.nav_view);

        // Update nav header for the first time
        updateNavHeader();

        // Find NavHostFragment

        // Find NavHostFragment
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();

            // Configure App Bar
            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.nav_explore,
                    R.id.nav_profile
            ).setOpenableLayout(drawerLayout).build();

            // Setup ActionBar with NavController
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

            // Setup Bottom Navigation with NavController
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            NavigationUI.setupWithNavController(bottomNav, navController);

            // Hide bottom nav inside course details
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() == R.id.nav_course_details) {
                    bottomNav.setVisibility(View.GONE);
                } else {
                    bottomNav.setVisibility(View.VISIBLE);
                }
            });

            // Setup Navigation Drawer
            NavigationUI.setupWithNavController(navigationView, navController);

            // Handle Navigation Drawer Item Selection
            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_about) {
                    navController.navigate(R.id.action_global_about);
                } else if (id == R.id.nav_logout) {
                    handleLogout();
                }
                drawerLayout.closeDrawers();
                return true;
            });
            // Listen for destination changes to show/hide search icon
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (searchMenuItem != null) {
                    boolean isExplore = destination.getId() == R.id.nav_explore;
                    searchMenuItem.setVisible(isExplore);
                    if (!isExplore) {
                        // Collapse the search view when leaving Explore
                        searchMenuItem.collapseActionView();
                    }
                }
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        searchMenuItem = menu.findItem(R.id.nav_search);
        
        if (searchMenuItem != null) {
            androidx.appcompat.widget.SearchView searchView = (androidx.appcompat.widget.SearchView) searchMenuItem.getActionView();
            if (searchView == null) {
                searchMenuItem.setActionView(new androidx.appcompat.widget.SearchView(this));
                searchView = (androidx.appcompat.widget.SearchView) searchMenuItem.getActionView();
            }

            if (searchView != null) {
                searchView.setQueryHint("Search courses...");
                searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        return false;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        dispatchSearchQuery(newText);
                        return true;
                    }
                });
            }
        }
        return true;
    }

    private void dispatchSearchQuery(String query) {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            androidx.fragment.app.Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
            if (currentFragment instanceof com.example.creative_learn.ui.explore.ExploreFragment) {
                ((com.example.creative_learn.ui.explore.ExploreFragment) currentFragment).filterCourses(query);
            }
        }
    }

    public void collapseSearch() {
        if (searchMenuItem != null) {
            searchMenuItem.collapseActionView();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    private void handleLogout() {
        sessionManager.logout();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void updateNavHeader() {
        NavigationView navigationView = findViewById(R.id.nav_view);
        if (navigationView == null) return;

        View headerView = navigationView.getHeaderView(0);
        if (headerView == null) return;

        TextView headerName = headerView.findViewById(R.id.nav_header_name);
        android.widget.ImageView headerProfileImage = headerView.findViewById(R.id.nav_header_profile_image);

        if (sessionManager == null) sessionManager = new SessionManager(this);
        if (databaseHelper == null) databaseHelper = new DatabaseHelper(this);

        String userEmail = sessionManager.getUserEmail();
        String userName = databaseHelper.getUserName(userEmail);
        
        if (headerName != null) {
            if (userName != null && !userName.isEmpty()) {
                headerName.setText(userName);
            } else {
                headerName.setText("Welcome User");
            }
        }

        if (headerProfileImage != null) {
            String profileImagePath = databaseHelper.getProfileImage(userEmail);
            if (profileImagePath != null && !profileImagePath.isEmpty()) {
                android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(profileImagePath);
                if (bitmap != null) {
                    headerProfileImage.setImageBitmap(bitmap);
                }
            } else {
                headerProfileImage.setImageResource(R.drawable.ic_profile);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}