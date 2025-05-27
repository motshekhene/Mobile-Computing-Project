package com.example.dijotracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class FirstCustomerPage extends AppCompatActivity {

    private String cusId;  // Store customer ID
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private NavigationView navView;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_page);  // your updated layout with DrawerLayout

        // Initialize Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize DrawerLayout and NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);

        // Setup the hamburger toggle button for drawer
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Get Cus_Id passed from LogInPage
        cusId = getIntent().getStringExtra("Cus_Id");

        // Apply window insets padding (for status and navigation bars)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Button listeners
        Button btnRes3 = findViewById(R.id.btnRes3);
        btnRes3.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, Restaurants.class);
            startActivity(i);
        });

        Button btnOrder3 = findViewById(R.id.btnOrders3);
        btnOrder3.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, MyOrdersCustomer.class);
            i.putExtra("Cus_Id", cusId); // Pass the customer ID
            startActivity(i);
        });

        Button btnBack0 = findViewById(R.id.btnBack0);
        btnBack0.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, LogInPage.class);
            startActivity(i);
        });

        Button btnView = findViewById(R.id.btnViewAccount);
        btnView.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, customer_profile.class);
            i.putExtra("Cus_Id", cusId);
            startActivity(i);
        });

        // Navigation drawer menu item clicks
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(FirstCustomerPage.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                startActivity(new Intent(FirstCustomerPage.this, Restaurants.class));
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(FirstCustomerPage.this, HelpPage.class));
            } else if(id==R.id.nav_order_history){
                Intent i = new Intent(FirstCustomerPage.this, MyOrdersCustomer.class);
                i.putExtra("Cus_Id", cusId); // Pass the customer ID
                startActivity(i);
            }
            else if (id == R.id.home) {
                startActivity(new Intent(FirstCustomerPage.this, FirstCustomerPage.class));

            }

            else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(FirstCustomerPage.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(FirstCustomerPage.this, LogInPage.class);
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

    @Override
    public void onBackPressed() {
        if(drawerLayout.isDrawerOpen(GravityCompat.START)){
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
