package com.example.dijotracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.view.Menu;
import android.view.MenuItem;

import com.google.android.material.navigation.NavigationView;

public class FirstStaffPage extends AppCompatActivity {

    private String staffId;
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private NavigationView navView;
    private SharedPreferences prefs;  // add prefs

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_page);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // DrawerLayout and NavigationView setup
        drawerLayout = findViewById(R.id.main); // your DrawerLayout ID
        navView = findViewById(R.id.nav_view);  // your NavigationView ID

        // Setup ActionBarDrawerToggle to sync drawer & toolbar hamburger icon
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Apply window insets padding
        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Retrieve Staff_Id from intent
        staffId = getIntent().getStringExtra("Staff_Id");
        Log.d("FirstStaffPage", "Staff ID Retrieved: " + staffId);
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown";
            Log.e("FirstStaffPage", "Staff ID is missing!");
        }

        // Initialize prefs to get the role
        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        String role = prefs.getString("role", "unknown");

        // Hide Restaurants menu item if user role is "staff"
        Menu menu = navView.getMenu();
        if ("staff".equals(role)) {
            MenuItem restaurantsItem = menu.findItem(R.id.restaurants);
            if (restaurantsItem != null) {
                restaurantsItem.setVisible(false);
            }
        }

        // NavigationView item click handling
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.home) {
                // Already on home page, maybe just close drawer
            } else if (id == R.id.home) {
                openProfile();

            } else if (id == R.id.nav_order_history) {
                openOrdersList();
            } else if (id == R.id.nav_about_us) {
                startActivity(new Intent(FirstStaffPage.this, AboutPage.class));
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(FirstStaffPage.this, HelpPage.class));
            }
            else if(id==R.id.restaurants){
                startActivity(new Intent(FirstStaffPage.this, Restaurants.class));
            }
            else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(FirstStaffPage.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(FirstStaffPage.this, LogInPage.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();
            }
        //gg
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Buttons click listeners
        Button btnAddOrder4 = findViewById(R.id.btnAddOrder4);
        btnAddOrder4.setOnClickListener(view -> openAddOrders());

        Button btnViewprofile = findViewById(R.id.btnViewAcc);
        btnViewprofile.setOnClickListener(view -> openProfile());

        Button btnView4 = findViewById(R.id.btnView4);
        btnView4.setOnClickListener(view -> openOrdersList());
    }

    // Override back press to close drawer if open
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    // Navigation helper methods
    private void openOrdersList() {
        Intent intent = new Intent(FirstStaffPage.this, OrdersListActivity.class);
        intent.putExtra("Staff_Id", staffId);
        intent.putExtra("fromActivity", "FirstStaffPage");
        Log.d("FirstStaffPage", "Navigating to OrdersListActivity with Staff ID: " + staffId);
        startActivity(intent);
    }

    private void openAddOrders() {
        Intent intent = new Intent(FirstStaffPage.this, AddOrdersStaff.class);
        intent.putExtra("Staff_Id", staffId);
        Log.d("FirstStaffPage", "Navigating to AddOrdersStaff with Staff ID: " + staffId);
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(FirstStaffPage.this, staff_profile.class);
        intent.putExtra("Staff_Id", staffId);
        Log.d("FirstStaffPage", "Navigating to staff_profile with Staff ID: " + staffId);
        startActivity(intent);
    }
}
