package com.example.dijotracker;

import androidx.appcompat.app.AlertDialog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

public class Restaurants extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private RecyclerView recyclerView;
    public RestaurantAdapter adapter;
    private SharedPreferences prefs;
    private String cusId;  // Store customer ID
    public ArrayList<Restaurant> restaurantList;
    private EditText searchBar;
    private TextView emptyTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurants);
        cusId = getIntent().getStringExtra("Cus_Id");

        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        // Toolbar and drawer setup
        drawerLayout = findViewById(R.id.restaurant_drawer);
        NavigationView navView = findViewById(R.id.nav_view_restaurants);
        Toolbar toolbar = findViewById(R.id.restaurant_toolbar);
        setSupportActionBar(toolbar);

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Hide 'Restaurants' menu item for staff
        String role = prefs.getString("role", "unknown");
        Menu menu = navView.getMenu();
        if ("staff".equals(role)) {
            MenuItem restaurantsItem = menu.findItem(R.id.restaurants);
            if (restaurantsItem != null) {
                restaurantsItem.setVisible(false);
            }
        }

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(Restaurants.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(Restaurants.this, HelpPage.class));
            } else if (id == R.id.home) {
                startActivity(new Intent(Restaurants.this, FirstStaffPage.class));
            } else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(Restaurants.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            finishAffinity();  // Close all activities and exit app
                        })
                        .setNegativeButton("No", (dialog, which) -> {
                            dialog.dismiss();   // Just dismiss the dialog
                        })
                        .show();
            } else if (id == R.id.nav_order_history) {
                Intent i = new Intent(Restaurants.this, MyOrdersCustomer.class);
                i.putExtra("Cus_Id", cusId);
                startActivity(i);
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Initialize views
        recyclerView = findViewById(R.id.restaurantRecyclerView);
        searchBar = findViewById(R.id.searchBar);
        emptyTextView = findViewById(R.id.emptyTextView);

        // Restaurant list
        restaurantList = new ArrayList<>();
        restaurantList.add(new Restaurant("Kotalicious", "Bite into Bliss!", 5, R.drawable.kotalicious));
        restaurantList.add(new Restaurant("KFC", "It’s finger licking good", 4, R.drawable.kfc));
        restaurantList.add(new Restaurant("McDonalds", "I'm Lovin' It", 5, R.drawable.mcdonalds));
        restaurantList.add(new Restaurant("Galitos", "FIERY, FRESH, FLAME-GRILLED CHICKEN", 5, R.drawable.galitos));
        restaurantList.add(new Restaurant("Debonairs Pizza", "Try Something Different", 5, R.drawable.debonairs));
        restaurantList.add(new Restaurant("Yamampela Fast Food", "Laugh Your Way to Deliciousness!", 5, R.drawable.yamampela1));
        restaurantList.add(new Restaurant("Chicken Licken", "Chicken Licken - We're on fire!", 5, R.drawable.chickenlicken));

        // Set up RecyclerView
        adapter = new RestaurantAdapter(restaurantList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Search functionality
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
                searchBar.postDelayed(() -> {
                    if (adapter.getFilteredListSize() == 0) {
                        emptyTextView.setVisibility(TextView.VISIBLE);
                    } else {
                        emptyTextView.setVisibility(TextView.GONE);
                    }
                }, 100);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
 //v
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
