package com.example.dijotracker;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AddOrdersStaff extends AppCompatActivity {

    private ViewPager2 imageSlider;
    private Handler sliderHandler;
    private Runnable sliderRunnable;
    private List<Integer> imageList;
    private List<String> restaurantNames;

    private EditText edtCustomerName, edtCustomerID, edtOrderType;
    private TextView tvStaffID, orderTimeTextView;
    private Button btnAddOrder, btnViewOrders;

    private Handler timeHandler;
    private Runnable timeUpdater;

    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private Toolbar toolbar;

    private SharedPreferences prefs;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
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

        // Initialize SharedPreferences
        prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);

        // Hide Restaurants menu item if user is staff
        String staffIdForMenu = prefs.getString("staff_id", null);
        if (staffIdForMenu != null && !staffIdForMenu.isEmpty()) {
            Menu navMenu = navView.getMenu();
            MenuItem restaurantsItem = navMenu.findItem(R.id.restaurants);
            if (restaurantsItem != null) {
                restaurantsItem.setVisible(false);
            }
        }

        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_about_us) {
                startActivity(new Intent(AddOrdersStaff.this, AboutPage.class));
            } else if (id == R.id.restaurants) {
                startActivity(new Intent(AddOrdersStaff.this, Restaurants.class));
            } else if (id == R.id.nav_help_support) {
                startActivity(new Intent(AddOrdersStaff.this, HelpPage.class));
            } else if (id == R.id.home) {
                startActivity(new Intent(AddOrdersStaff.this, FirstStaffPage.class));
            }
            else if(id == R.id.nav_order_history){
                String currentStaffID = prefs.getString("staff_id", "unknown");
                Intent i = new Intent(AddOrdersStaff.this, OrdersListActivity.class);
                i.putExtra("Staff_Id", currentStaffID);
                i.putExtra("fromActivity", "AddOrdersStaff");
                startActivity(i);
            }
            else if (id == R.id.nav_logout) {
                new AlertDialog.Builder(AddOrdersStaff.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to log out?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            Intent intent = new Intent(AddOrdersStaff.this, LogInPage.class);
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

        // Find views
        orderTimeTextView = findViewById(R.id.textViewOrderTime);
        edtCustomerName = findViewById(R.id.edtCustomerName);
        edtCustomerID = findViewById(R.id.edtCustomerID);
        edtOrderType = findViewById(R.id.edtOrderType);
        tvStaffID = findViewById(R.id.tvStaffID);
        btnAddOrder = findViewById(R.id.btnAddOrder);
        btnViewOrders = findViewById(R.id.btnViewOrders);

        // Get Staff ID from intent or prefs
        String staffId = getIntent().getStringExtra("Staff_Id");
        if (staffId == null || staffId.isEmpty()) {
            staffId = prefs.getString("staff_id", "unknown");
        } else {
            prefs.edit().putString("staff_id", staffId).apply();
        }
        tvStaffID.setText("Staff ID: " + staffId);

        // Time updater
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

        btnViewOrders.setOnClickListener(view -> {
            String currentStaffID = prefs.getString("staff_id", "unknown");
            Intent i = new Intent(AddOrdersStaff.this, OrdersListActivity.class);
            i.putExtra("Staff_Id", currentStaffID);
            i.putExtra("fromActivity", "AddOrdersStaff");
            startActivity(i);
        });

        btnAddOrder.setOnClickListener(v -> {
            String customerName = edtCustomerName.getText().toString().trim();
            String customerID = edtCustomerID.getText().toString().trim();
            String orderType = edtOrderType.getText().toString().trim();
            String currentStaffID = prefs.getString("staff_id", "unknown");

            if (customerName.isEmpty() || customerID.isEmpty() || orderType.isEmpty() || currentStaffID.equals("unknown")) {
                Toast.makeText(AddOrdersStaff.this, "Please fill in all fields and ensure you are logged in", Toast.LENGTH_SHORT).show();
            } else {
                String orderTime = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());

                String message = "Customer Name: " + customerName +
                        "\nCustomer ID: " + customerID +
                        "\nOrder Type: " + orderType +
                        "\nStaff ID: " + currentStaffID +
                        "\nOrder Time: " + orderTime;

                SpannableString spannableMessage = new SpannableString(message);
                spannableMessage.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), 0, message.length(), 0);

                new android.app.AlertDialog.Builder(AddOrdersStaff.this)
                        .setTitle("Confirm Order")
                        .setMessage(spannableMessage)
                        .setPositiveButton("Confirm", (dialog, which) -> {
                            sendOrderToServer(customerName, customerID, orderType, currentStaffID);
                            String orderStatus = "Pending";
                            Order newOrder = new Order(0, customerName, customerID, orderType, orderTime, orderStatus, currentStaffID);

                            OrderStorage.addOrder(newOrder);
                            Toast.makeText(AddOrdersStaff.this, "Order added successfully!", Toast.LENGTH_SHORT).show();
                            edtCustomerName.setText("");
                            edtCustomerID.setText("");
                            edtOrderType.setText("");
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

        restaurantNames = Arrays.asList(
                "Debonairs",     // ID 1
                "KFC",           // ID 2
                "McDonald's",    // ID 3
                "Yamampela",     // ID 4
                "Kotalicious",   // ID 5
                "Galitos"        // ID 6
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

    private void sendOrderToServer(String customerName, String customerID, String orderType, String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/orderasstaff.php";
        OkHttpClient client = new OkHttpClient();

        int currentImagePosition = imageSlider.getCurrentItem();
        String selectedRestaurantName = restaurantNames.get(currentImagePosition);
        int restaurantId = getRestaurantIdByName(selectedRestaurantName);

        if (restaurantId == -1) {
            runOnUiThread(() -> Toast.makeText(this, "Unknown restaurant selected.", Toast.LENGTH_SHORT).show());
            return;
        }

        RequestBody formBody = new FormBody.Builder()
                .add("Res_id", String.valueOf(restaurantId))
                .add("Cus_id", customerID)
                .add("Order_type", orderType)
                .add("Staff_id", staffId)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .post(formBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(AddOrdersStaff.this, "Failed to send order: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                runOnUiThread(() -> {
                    if (response.isSuccessful()) {
                        Toast.makeText(AddOrdersStaff.this, "Order sent: " + responseBody, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(AddOrdersStaff.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private int getRestaurantIdByName(String name) {
        switch (name) {
            case "Debonairs":
                return 1;
            case "KFC":
                return 2;
            case "McDonald's":
                return 3;
            case "Yamampela":
                return 4;
            case "Kotalicious":
                return 5;
            case "Galitos":
                return 6;
            default:
                return -1;
        }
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
