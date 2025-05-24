package com.example.dijotracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddOrdersStaff extends AppCompatActivity {

    private ViewPager2 imageSlider;
    private Handler sliderHandler;
    private Runnable sliderRunnable;
    private List<Integer> imageList;

    private EditText edtCustomerName, edtCustomerID, edtOrderType,edtStaffID;
    private Button btnAddOrder, btnViewOrders;

    private TextView orderTimeTextView;
    private Handler timeHandler;
    private Runnable timeUpdater;

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private Toolbar toolbar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_addodder_staff);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup toolbar and navigation drawer
        drawerLayout = findViewById(R.id.staff_drawer);
        navView = findViewById(R.id.nav_view_staff);
        toolbar = findViewById(R.id.staff_toolbar);
        setSupportActionBar(toolbar);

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
                startActivity(new Intent(AddOrdersStaff.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                startActivity(new Intent(AddOrdersStaff.this, Restaurants.class));
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(AddOrdersStaff.this, HelpPage.class));
            } else if (id == R.id.home) {
                startActivity(new Intent(AddOrdersStaff.this, Welcome.class));
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Find views
        orderTimeTextView = findViewById(R.id.textViewOrderTime);
        edtCustomerName = findViewById(R.id.edtCustomerName);
        edtCustomerID = findViewById(R.id.edtCustomerID);
        edtOrderType = findViewById(R.id.edtOrderType);
        btnAddOrder = findViewById(R.id.btnAddOrder);
        btnViewOrders = findViewById(R.id.btnViewOrders);
        edtStaffID=findViewById(R.id.edtStaffID);

        // Live time updater
        timeHandler = new Handler(Looper.getMainLooper());
        timeUpdater = new Runnable() {
            @Override
            public void run() {
                String currentTime = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
                orderTimeTextView.setText("Order Time: " + currentTime);
                timeHandler.postDelayed(this, 1000);
            }
        };
        timeHandler.post(timeUpdater);

        // View orders button
        btnViewOrders.setOnClickListener(view -> {
            Intent i = new Intent(AddOrdersStaff.this, OrdersListActivity.class);
            startActivity(i);
        });

        // Add order button
        btnAddOrder.setOnClickListener(v -> {
            String customerName = edtCustomerName.getText().toString().trim();
            String customerID = edtCustomerID.getText().toString().trim();
            String orderType = edtOrderType.getText().toString().trim();
            String StaffID=edtStaffID.getText().toString().trim();

            if (customerName.isEmpty() || customerID.isEmpty() || orderType.isEmpty() || StaffID.isEmpty()) {
                Toast.makeText(AddOrdersStaff.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                String orderTime = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());

                String message = "Customer Name: " + customerName +
                        "\nCustomer ID: " + customerID +
                        "\nOrder Type: " + orderType +
                        "\nStaffID :"+StaffID+
                        "\nOrder Time: " + orderTime;

                SpannableString spannableMessage = new SpannableString(message);
                spannableMessage.setSpan(
                        new StyleSpan(android.graphics.Typeface.BOLD),
                        0,
                        message.length(),
                        0
                );

                new android.app.AlertDialog.Builder(AddOrdersStaff.this)
                        .setTitle("Confirm Order")
                        .setMessage(spannableMessage)
                        .setPositiveButton("Confirm", (dialog, which) -> {
                            Order newOrder = new Order(customerName, customerID, orderType, orderTime,StaffID);
                            OrderStorage.addOrder(newOrder);

                            Toast.makeText(AddOrdersStaff.this, "Order added successfully!", Toast.LENGTH_SHORT).show();

                            edtCustomerName.setText("");
                            edtCustomerID.setText("");
                            edtOrderType.setText("");
                            edtStaffID.setText("");
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        // Image slider setup
        imageSlider = findViewById(R.id.imageSlider);
        imageList = Arrays.asList(
                R.drawable.debonairs,
                R.drawable.kfc,
                R.drawable.mcdonalds,
                R.drawable.yamampela1,
                R.drawable.kotalicious,
                R.drawable.galitos
        );

        ImageSliderAdapter adapter = new ImageSliderAdapter(imageList);
        imageSlider.setAdapter(adapter);

        sliderHandler = new Handler(Looper.getMainLooper());
        sliderRunnable = new Runnable() {
            @Override
            public void run() {
                int nextItem = (imageSlider.getCurrentItem() + 1) % imageList.size();
                imageSlider.setCurrentItem(nextItem, true);
                sliderHandler.postDelayed(this, 3000);
            }
        };
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
        timeHandler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 3000);
        timeHandler.post(timeUpdater);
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
