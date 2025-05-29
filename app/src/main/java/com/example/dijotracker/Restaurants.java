package com.example.dijotracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class Restaurants extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private RecyclerView recyclerView;
    public RestaurantAdapter adapter;
    public ArrayList<Restaurant> restaurantList;
    private EditText searchBar;
    private TextView emptyTextView;

    private NavigationView navView;
    private SharedPreferences prefs;

    private static final String RESTAURANT_URL = "https://lamp.ms.wits.ac.za/home/s2840850/get_restaurants_ratings.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurants);

        // Toolbar and Drawer setup
        drawerLayout = findViewById(R.id.restaurant_drawer);
        navView = findViewById(R.id.nav_view_restaurants);
        Toolbar toolbar = findViewById(R.id.restaurant_toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(Restaurants.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(Restaurants.this, HelpPage.class));
            } else if (id == R.id.home) {
                startActivity(new Intent(Restaurants.this, FirstCustomerPage.class));
            } else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(Restaurants.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(Restaurants.this, LogInPage.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .show();
            }
            else if (id == R.id.nav_order_history) {
                String currentStaffID = prefs.getString("staff_id", "unknown");
                Intent i = new Intent(Restaurants.this, OrdersListActivity.class);
                i.putExtra("Staff_Id", currentStaffID);
                i.putExtra("fromActivity", "Restaurants");
                startActivity(i);
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Initialize views
        recyclerView = findViewById(R.id.restaurantRecyclerView);
        searchBar = findViewById(R.id.searchBar);
        emptyTextView = findViewById(R.id.emptyTextView);

        restaurantList = new ArrayList<>();
        adapter = new RestaurantAdapter(restaurantList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Filter result listener
        adapter.setOnFilterResultListener(size -> {
            if (size == 0) {
                emptyTextView.setVisibility(TextView.VISIBLE);
            } else {
                emptyTextView.setVisibility(TextView.GONE);
            }
        });

        fetchRestaurantsFromServer();

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s); // filtering is async; listener handles empty state
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchRestaurantsFromServer() {
        StringRequest request = new StringRequest(Request.Method.GET, RESTAURANT_URL,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        restaurantList.clear();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            String name = obj.getString("name");
                            float rating = (float) obj.getDouble("rating");

                            int imageResId = getImageForRestaurant(name);
                            String slogan = getSloganForRestaurant(name);

                            restaurantList.add(new Restaurant(name, slogan, rating, imageResId));
                        }

                        // Update adapter's full list and notify
                        adapter.updateFullList(restaurantList);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> error.printStackTrace()
        );

        Volley.newRequestQueue(this).add(request);
    }

    private int getImageForRestaurant(String name) {
        switch (name.toLowerCase()) {
            case "kotalicious": return R.drawable.kotalicious;
            case "kfc": return R.drawable.kfc;
            case "mcdonalds": return R.drawable.mcdonalds;
            case "galitos": return R.drawable.galitos;
            case "debonairs pizza": return R.drawable.debonairs;
            case "yamampela fast food": return R.drawable.yamampela1;
            case "chicken licken": return R.drawable.chickenlicken;
            default: return R.drawable.debonairs;
        }
    }

    private String getSloganForRestaurant(String name) {
        switch (name.toLowerCase()) {
            case "kotalicious": return "Where flavor meets value!";
            case "kfc": return "Finger Lickin’ Good!";
            case "mcdonalds": return "I’m lovin’ it.";
            case "galitos": return "Flame-grilled perfection.";
            case "debonairs pizza": return "Try Something Amazing.";
            case "yamampela fast food": return "Your local flavor hub!";
            case "chicken licken": return "Soul food for the people.";
            default: return "Delicious food awaits!";
        }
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
