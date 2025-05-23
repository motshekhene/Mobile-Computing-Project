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

public class FirstCustomerPage extends AppCompatActivity {

    private String cusId;  // Store customer ID

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_page);

        // Get Cus_Id passed from LogInPage
        String cusId = getIntent().getStringExtra("Cus_Id");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnRes3 = findViewById(R.id.btnRes3);
        btnRes3.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, Restaurants.class);
            startActivity(i);
        });

        Button btnView = findViewById(R.id.btnViewAccount);
        btnView.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, customer_profile.class);
            i.putExtra("Cus_Id", cusId);
            startActivity(i);
        });

    }
}
