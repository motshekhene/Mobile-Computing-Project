package com.example.dijotracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import android.view.Menu;
import android.view.MenuItem;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class staff_profile extends AppCompatActivity {

    private TextView staffId, staffName, staffLastName, staffAge, staffGender, staffPhone, staffEmail;
    private String staffIdValue;

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private Toolbar toolbar;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_profile);

        // Initialize SharedPreferences
        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        // Setup toolbar and navigation drawer
        drawerLayout = findViewById(R.id.main);
        navView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Hide 'Restaurants' menu item for staff users
        String role = prefs.getString("role", "unknown");
        if ("staff".equals(role)) {
            Menu menu = navView.getMenu();
            MenuItem restaurantsItem = menu.findItem(R.id.restaurants);
            if (restaurantsItem != null) {
                restaurantsItem.setVisible(false);
            }
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(staff_profile.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                startActivity(new Intent(staff_profile.this, Restaurants.class));
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(staff_profile.this, HelpPage.class));
            } else if (id == R.id.home) {
                startActivity(new Intent(staff_profile.this, FirstStaffPage.class));
            } else if (id == R.id.nav_order_history) {
                String currentStaffID = prefs.getString("staff_id", "unknown");
                Intent i = new Intent(staff_profile.this, OrdersListActivity.class);
                i.putExtra("Staff_Id", currentStaffID);
                i.putExtra("fromActivity", "staff_profile");
                startActivity(i);
            } else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(staff_profile.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(staff_profile.this, LogInPage.class);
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

        // Find TextViews
        staffId = findViewById(R.id.staffId);
        staffName = findViewById(R.id.staffName);
        staffLastName = findViewById(R.id.staffLastName);
        staffAge = findViewById(R.id.staffAge);
        staffGender = findViewById(R.id.staffGender);
        staffPhone = findViewById(R.id.staffPhone);
        staffEmail = findViewById(R.id.staffEmail);

        // Get Staff_Id from intent or SharedPreferences fallback
        staffIdValue = getIntent().getStringExtra("Staff_Id");
        if (staffIdValue == null || staffIdValue.isEmpty()) {
            staffIdValue = prefs.getString("staff_id", "");
        } else {
            prefs.edit().putString("staff_id", staffIdValue).apply();
        }

        if (staffIdValue == null || staffIdValue.isEmpty()) {
            Toast.makeText(this, "Staff ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        staffId.setText(staffIdValue);

        fetchStaffProfile(staffIdValue);
    }

    private void fetchStaffProfile(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/staff_profile.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("Server Response", response);
                    try {
                        JSONObject json = new JSONObject(response);

                        if (json.has("error")) {
                            Toast.makeText(staff_profile.this, json.getString("error"), Toast.LENGTH_SHORT).show();
                        } else {
                            staffName.setText(json.optString("Staff_Fname", "N/A"));
                            staffLastName.setText(json.optString("Staff_Lname", "N/A"));
                            staffAge.setText(json.optString("Staff_Age", "Unknown"));
                            staffGender.setText(json.optString("Staff_Gender", "Unknown"));
                            staffPhone.setText(json.optString("Staff_Phone", "No phone"));
                            staffEmail.setText(json.optString("Staff_Email", "No email"));
                        }
                    } catch (JSONException e) {
                        Log.e("JSON Error", "Parsing error: " + e.getMessage());
                        Toast.makeText(staff_profile.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Volley Error", "Error: " + error.getMessage());
                    Toast.makeText(staff_profile.this, "Request failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("Staff_Id", staffId);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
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
