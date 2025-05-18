package com.example.dijotracker;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class Restaurants extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RestaurantAdapter adapter;
    private ArrayList<Restaurant> restaurantList;
    private EditText searchBar;
    private TextView emptyTextView; // 👈 Added for "Restaurant not found"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurants);

        // Initialize views
        recyclerView = findViewById(R.id.restaurantRecyclerView);
        searchBar = findViewById(R.id.searchBar);
        emptyTextView = findViewById(R.id.emptyTextView); // 👈 Connect the TextView

        // Create a list of restaurants
        restaurantList = new ArrayList<>();
        restaurantList.add(new Restaurant("Kotalicious", "Bite into Bliss!", 5, R.drawable.kotalicious));
        restaurantList.add(new Restaurant("KFC", "It’s finger licking good", 4, R.drawable.kfc));
        restaurantList.add(new Restaurant("McDonalds", "I'm Lovin' It", 5, R.drawable.mcdonalds));
        restaurantList.add(new Restaurant("Galitos", "FIERY, FRESH, FLAME-GRILLED CHICKEN", 5, R.drawable.galitos));
        restaurantList.add(new Restaurant("Debonairs Pizza", "Try Something Different", 5, R.drawable.debonairs));
        restaurantList.add(new Restaurant("Yamampela Fast Food", "Laugh Your Way to Deliciousness!", 5, R.drawable.yamampela1));
        restaurantList.add(new Restaurant("Chicken Licken", "Chicken Licken - We're on fire!", 5, R.drawable.chickenlicken));

        // Initialize adapter
        adapter = new RestaurantAdapter(restaurantList);

        // Set up RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Add search functionality 🔍 with result check
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s, filteredCount -> {
                    // Show or hide the "not found" message
                    if (filteredCount == 0) {
                        emptyTextView.setVisibility(TextView.VISIBLE);
                    } else {
                        emptyTextView.setVisibility(TextView.GONE);
                    }
                });
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}
