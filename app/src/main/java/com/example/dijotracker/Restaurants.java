package com.example.dijotracker;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class Restaurants extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RestaurantAdapter adapter;
    private ArrayList<Restaurant> restaurantList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurants);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.restaurantRecyclerView);

        // Create a list of restaurants
        restaurantList = new ArrayList<>();
        restaurantList.add(new Restaurant("Kotalicious", "Bite into Bliss!",5, R.drawable.kotalicious));
        restaurantList.add(new Restaurant("KFC", "Its finger licking good", 4,R.drawable.kfc));
        restaurantList.add(new Restaurant("McDonalds", "I'm Lovin' It",5, R.drawable.mcdonalds));
        restaurantList.add(new Restaurant("Galitos", "FIERY, FRESH, FLAME-GRILLED CHICKEN",5, R.drawable.galitos));
        restaurantList.add(new Restaurant("Debonairs Pizza", "Try Something Different",5, R.drawable.debonairs));
        restaurantList.add(new Restaurant("Yamampela Fast Food", "Laugh Your Way to Deliciousness!",5, R.drawable.yamampela1));
        restaurantList.add(new Restaurant("Chicken Licken", "Chicken Licken - We're on fire!",5, R.drawable.chickenlicken));



        // Initialize the adapter
        adapter = new RestaurantAdapter(restaurantList);

        // Set the layout manager and adapter
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
}
