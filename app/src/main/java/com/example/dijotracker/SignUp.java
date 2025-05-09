package com.example.dijotracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SignUp extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnBack2 = findViewById(R.id.btnBack2);
        btnBack2.setOnClickListener(view -> {
            Intent i = new Intent(SignUp.this, LogInPage.class);
            startActivity(i);
        });


        Button btnContinue = findViewById(R.id.btnContinue);
        btnContinue.setOnClickListener(view -> {
            Intent i = new Intent(SignUp.this,PasswordCreation.class);
            startActivity(i);
        });


        Spinner spnGender1 = findViewById(R.id.spnGender1);
        String[] arrItems = {"Select gender:", "Male", "Female", "Other"};

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                arrItems
        ) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;  // Disable the first item (Select gender)
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                if (position == 0) {
                    tv.setTextColor(Color.GRAY);
                } else {
                    tv.setTextColor(Color.BLACK);
                }
                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnGender1.setAdapter(adapter);
        spnGender1.setSelection(0);
    }
}
