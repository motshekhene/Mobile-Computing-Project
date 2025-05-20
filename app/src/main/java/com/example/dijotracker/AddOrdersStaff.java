package com.example.dijotracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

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

    private EditText edtCustomerName, edtCustomerID, edtOrderType, edtStaffName;
    private Button btnAddOrder, btnViewOrders;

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

        // Button to open orders list activity
        btnViewOrders = findViewById(R.id.btnViewOrders);
        btnViewOrders.setOnClickListener(view -> {
            Intent i = new Intent(AddOrdersStaff.this, OrdersListActivity.class);
            startActivity(i);
        });

        // Set current date and time in the TextView
        TextView orderTimeTextView = findViewById(R.id.textViewOrderTime);
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());
        String currentDateTime = sdf.format(new Date());
        orderTimeTextView.setText("Order Time: " + currentDateTime);

        // Find input views
        edtCustomerName = findViewById(R.id.edtCustomerName);
        edtCustomerID = findViewById(R.id.edtCustomerID);
        edtOrderType = findViewById(R.id.edtOrderType);
        edtStaffName = findViewById(R.id.edtStaffName);
        btnAddOrder = findViewById(R.id.btnAddOrder);

        // Add button click listener
        btnAddOrder.setOnClickListener(v -> {
            String customerName = edtCustomerName.getText().toString().trim();
            String customerID = edtCustomerID.getText().toString().trim();
            String orderType = edtOrderType.getText().toString().trim();
            String staffName = edtStaffName.getText().toString().trim();

            if (customerName.isEmpty() || customerID.isEmpty() || orderType.isEmpty() || staffName.isEmpty()) {
                Toast.makeText(AddOrdersStaff.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                String orderTime = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());

                Order newOrder = new Order(customerName, customerID, orderType, staffName, orderTime);

                // Add order to shared storage
                OrderStorage.addOrder(newOrder);

                Toast.makeText(AddOrdersStaff.this, "Order added successfully!", Toast.LENGTH_SHORT).show();

                edtCustomerName.setText("");
                edtCustomerID.setText("");
                edtOrderType.setText("");
                edtStaffName.setText("");
            }
        });

        // Initialize image slider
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }
}
