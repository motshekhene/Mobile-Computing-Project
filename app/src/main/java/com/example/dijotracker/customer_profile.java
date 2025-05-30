package com.example.dijotracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class customer_profile extends AppCompatActivity {

    public TextView customerId, customerName, customerLastName, customerAge, customerGender, customerPhone, customerEmail;
    private String customerIdValue;

    private String cusId;
    private SharedPreferences prefs;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        // Setup toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Setup hamburger toggle
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        cusId = prefs.getString("customer_id", null);
        // Handle navigation drawer clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(customer_profile.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                startActivity(new Intent(customer_profile.this, Restaurants.class));
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(customer_profile.this, HelpPage.class));
            } else if (id == R.id.home) {
                startActivity(new Intent(customer_profile.this, Welcome.class));
            }
            else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(customer_profile.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(customer_profile .this, LogInPage.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();
            }
            else if(id==R.id.nav_order_history){
                Intent i = new Intent(customer_profile.this, MyOrdersCustomer.class);
                i.putExtra("Cus_Id", cusId); // Pass the customer ID
                startActivity(i);
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Initialize customer info views
        customerId = findViewById(R.id.customerId);
        customerName = findViewById(R.id.customerName);
        customerLastName = findViewById(R.id.customerLastName);
        customerAge = findViewById(R.id.customerAge);
        customerGender = findViewById(R.id.customerGender);
        customerPhone = findViewById(R.id.customerPhone);
        customerEmail = findViewById(R.id.customerEmail);

        // Get Cus_Id from Intent or SharedPreferences
        customerIdValue = getIntent().getStringExtra("Cus_Id");

        if (customerIdValue == null || customerIdValue.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("user_data", MODE_PRIVATE);
            customerIdValue = prefs.getString("Cus_Id", null);
        } else {
            // Store the ID in SharedPreferences for future use
            SharedPreferences prefs = getSharedPreferences("user_data", MODE_PRIVATE);
            prefs.edit().putString("Cus_Id", customerIdValue).apply();
        }

        Log.d("CustomerProfile", "Loaded Cus_Id: " + customerIdValue);

        if (customerIdValue == null || customerIdValue.isEmpty()) {
            Toast.makeText(this, "Customer ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        fetchCustomerProfile(customerIdValue);


    }

    private void fetchCustomerProfile(String cusId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/cus_profile.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("Server Response", response);
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.has("error")) {
                            Toast.makeText(customer_profile.this, json.getString("error"), Toast.LENGTH_SHORT).show();
                        } else {
                            customerId.setText(json.optString("Cus_Id", "N/A"));
                            customerName.setText(json.optString("Cus_Fname", "N/A"));
                            customerLastName.setText(json.optString("Cus_Lname", "N/A"));
                            customerAge.setText(json.optString("Cus_Age", "Unknown"));
                            customerGender.setText(json.optString("Cus_Gender", "Unknown"));
                            customerPhone.setText(json.optString("Cus_Phone", "No phone"));
                            customerEmail.setText(json.optString("Cus_Email", "No email"));
                        }
                    } catch (JSONException e) {
                        Log.e("JSON Error", "Parsing error: " + e.getMessage());
                        Toast.makeText(customer_profile.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String errorMsg = error.getMessage();
                    Log.e("Volley Error", "Error: " + errorMsg);
                    Toast.makeText(customer_profile.this, "Request failed: " + (errorMsg != null ? errorMsg : "Unknown error"), Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("Cus_Id", cusId);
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
