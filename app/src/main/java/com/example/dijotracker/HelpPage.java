package com.example.dijotracker;

import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class HelpPage extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private SharedPreferences prefs;
    private ActionBarDrawerToggle toggle;
    private NavigationView navView;
    private String cusId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);  // your help layout XML

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // shows the back arrow
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        // Setup DrawerLayout and toggle button (hamburger)
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);

        toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Set padding for system bars (status, nav) on drawerLayout
        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        cusId = prefs.getString("customer_id", null);
        // HIDE "Restaurants" MENU ITEM IF USER IS STAFF
        String role = prefs.getString("role", "unknown");
        Menu menu = navView.getMenu();
        if ("staff".equals(role)) {
            MenuItem restaurantsItem = menu.findItem(R.id.restaurants);
            if (restaurantsItem != null) {
                restaurantsItem.setVisible(false);
            }
        }

        // Handle navigation drawer item clicks
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(HelpPage.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                startActivity(new Intent(HelpPage.this, Restaurants.class));
            } else if (id == R.id.nav_help_support) {
                // Already on HelpPage
            }else if (id == R.id.home) {
                if ("Customer".equalsIgnoreCase(role)) {
                    Intent intent = new Intent(HelpPage.this, FirstCustomerPage.class);
                    intent.putExtra("Cus_Id", cusId);
                    startActivity(intent);
                } else {
                    startActivity(new Intent(HelpPage.this, FirstStaffPage.class));
                }
            }
            else if (id == R.id.nav_order_history) {
                if ("Customer".equalsIgnoreCase(role)) {
                    Intent intent = new Intent(HelpPage.this, MyOrdersCustomer.class);
                    intent.putExtra("Cus_Id", cusId); // pass customer ID
                    startActivity(intent);
                } else if ("Staff".equalsIgnoreCase(role)) {
                    String currentStaffID = prefs.getString("staff_id", "unknown");
                    Intent i = new Intent(HelpPage.this, OrdersListActivity.class);
                    i.putExtra("Staff_Id", currentStaffID);
                    i.putExtra("fromActivity", "HelpPage");
                    startActivity(i);
                }


        }
            else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(HelpPage.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(HelpPage.this, LogInPage.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    // Handle toolbar back arrow press
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // go back to the previous activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
