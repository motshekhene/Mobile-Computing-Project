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

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_page);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnRes3=(Button) findViewById(R.id.btnRes3);
        btnRes3.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, Restaurants.class);
            startActivity(i);
        });
        Button btnViewAccount1=(Button) findViewById(R.id.btnViewAccount);
        btnViewAccount1.setOnClickListener(view -> {
            Intent i = new Intent(FirstCustomerPage.this, customer_profile.class);
            startActivity(i);
        });

    }
}