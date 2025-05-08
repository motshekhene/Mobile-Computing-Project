package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PasswordCreation extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_password_creation);

        // Handling system UI insets for edge-to-edge support
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize the buttons and EditTexts
        Button btnBack3 = findViewById(R.id.btnBack3);
        Button btnCreate = findViewById(R.id.btnCreate); // The button to check passwords
        EditText edtPassword1 = findViewById(R.id.edtPassword1);
        EditText edtPassword2 = findViewById(R.id.edtPassword2);


        btnBack3.setOnClickListener(view -> {
            Intent i = new Intent(PasswordCreation.this, SignUp.class);
            startActivity(i);
        });


        btnCreate.setOnClickListener(view -> {
            String password1 = edtPassword1.getText().toString().trim();
            String password2 = edtPassword2.getText().toString().trim();


            if (password1.equals(password2)) {

                Toast.makeText(getApplicationContext(), "Passwords match!", Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(getApplicationContext(), "Passwords do not match. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
