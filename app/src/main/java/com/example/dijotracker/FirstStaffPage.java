package com.example.dijotracker;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class FirstStaffPage extends AppCompatActivity {

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_page);

        // Get the Staff_Id passed from LogInPage
        String staffId = getIntent().getStringExtra("Staff_Id");

        // Ensure layout fits system windows properly
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Add Orders button
        Button btnAddOrder4 = findViewById(R.id.btnAddOrder4);
        btnAddOrder4.setOnClickListener(view -> {
            Intent i = new Intent(FirstStaffPage.this, AddOrdersStaff.class);
            i.putExtra("Staff_Id", staffId); // ✅ Pass Staff_Id
            startActivity(i);
        });

        // View Profile button
        Button btnViewprofile = findViewById(R.id.btnViewAcc);
        btnViewprofile.setOnClickListener(view -> {
            Intent i = new Intent(FirstStaffPage.this, staff_profile.class);
            i.putExtra("Staff_Id", staffId);
            startActivity(i);
        });

        Button btnView4 = findViewById(R.id.btnView4);
        btnView4.setOnClickListener(view -> {
            Intent i = new Intent(FirstStaffPage.this, OrdersListActivity.class);
            i.putExtra("Staff_Id", staffId);
            startActivity(i);
        });
    }
}
