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
        String staffId = getIntent().getStringExtra("Staff_Id");


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnAddOrder4=(Button) findViewById(R.id.btnAddOrder4);
        btnAddOrder4.setOnClickListener(view -> {
            Intent i = new Intent(FirstStaffPage.this, AddOrdersStaff.class);
            startActivity(i);
        });
        Button btnViewprofile = findViewById(R.id.btnViewAcc);
        btnViewprofile.setOnClickListener(view -> {
            Intent i = new Intent(FirstStaffPage.this, staff_profile.class);
            i.putExtra("Staff_Id", staffId);
            startActivity(i);
        });



    }
}
