package com.example.dijotracker;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class customer_profile extends AppCompatActivity {

    // Declare TextView variables
    private TextView customerId, customerName, customerLastName, customerAge, customerGender, customerPhone, customerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.customerInfoLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize TextViews
        customerId = findViewById(R.id.customerId);
        customerName = findViewById(R.id.customerName);
        customerLastName = findViewById(R.id.customerLastName);
        customerAge = findViewById(R.id.customerAge);
        customerGender = findViewById(R.id.customerGender);
        customerPhone = findViewById(R.id.customerPhone);
        customerEmail = findViewById(R.id.customerEmail);

        // Example: Set text from intent or API response
        // You can replace these with actual values from database or intent extras
        customerId.setText("101");
        customerName.setText("John");
        customerLastName.setText("Doe");
        customerAge.setText("30");
        customerGender.setText("Male");
        customerPhone.setText("1234567890");
        customerEmail.setText("john@example.com");
    }
}
