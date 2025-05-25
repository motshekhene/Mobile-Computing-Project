package com.example.dijotracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class FirstStaffPage extends AppCompatActivity {

    private String staffId; // ✅ Class-level variable

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_page);

        // Get the Staff_Id passed from LogInPage
        staffId = getIntent().getStringExtra("Staff_Id");

        // ✅ Debugging statement to check Staff ID
        Log.d("FirstStaffPage", "Staff ID Retrieved: " + staffId);

        // Ensure staffId is not null or empty
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown"; // Default value to avoid errors
            Log.e("FirstStaffPage", "Staff ID is missing!");
        }

        // Ensure layout fits system windows properly
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Add Orders button
        Button btnAddOrder4 = findViewById(R.id.btnAddOrder4);
        btnAddOrder4.setOnClickListener(view -> openAddOrders());

        // View Profile button
        Button btnViewprofile = findViewById(R.id.btnViewAcc);
        btnViewprofile.setOnClickListener(view -> openProfile());

        // View Orders button
        Button btnView4 = findViewById(R.id.btnView4);
        btnView4.setOnClickListener(view -> openOrdersList());
    }

    // ✅ Separate method to safely use `staffId`
    private void openOrdersList() {
        Intent intent = new Intent(FirstStaffPage.this, OrdersListActivity.class);
        intent.putExtra("Staff_Id", staffId);
        intent.putExtra("fromActivity", "FirstStaffPage");  // <-- Added this line
        Log.d("FirstStaffPage", "Navigating to OrdersListActivity with Staff ID: " + staffId);
        startActivity(intent);
    }

    private void openAddOrders() {
        Intent intent = new Intent(FirstStaffPage.this, AddOrdersStaff.class);
        intent.putExtra("Staff_Id", staffId);
        Log.d("FirstStaffPage", "Navigating to AddOrdersStaff with Staff ID: " + staffId);
        startActivity(intent);
    }

    private void openProfile() {
        Intent intent = new Intent(FirstStaffPage.this, staff_profile.class);
        intent.putExtra("Staff_Id", staffId);
        Log.d("FirstStaffPage", "Navigating to staff_profile with Staff ID: " + staffId);
        startActivity(intent);
    }
}
