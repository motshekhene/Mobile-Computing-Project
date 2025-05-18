package com.example.dijotracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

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
            if (validateFields()) {
                Intent i = new Intent(SignUp.this, PasswordCreation.class);
                startActivity(i);
            }
        });

        Spinner spnGender1 = findViewById(R.id.spnGender1);
        String[] arrItems = {"Select gender:", "Male", "Female", "Other"};

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                arrItems
        ) {
            @Override
            public boolean isEnabled(int iPosition) {
                return iPosition != 0;
            }

            @Override
            public View getDropDownView(int iPosition, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(iPosition, convertView, parent);
                TextView tv = (TextView) view;
                if (iPosition == 0) {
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

        EditText edtFname = findViewById(R.id.edtFName);
        EditText edtSurname = findViewById(R.id.edtSurname);
        EditText edtPhone = findViewById(R.id.edtPhone);
        EditText edtAge = findViewById(R.id.edtAge);
        Spinner spnGender = findViewById(R.id.spnGender1) ;
    }


    private boolean validateFields() {
        EditText edtFname = findViewById(R.id.edtFName);
        EditText edtSurname = findViewById(R.id.edtSurname);
        EditText edtPhone = findViewById(R.id.edtPhone);
        EditText edtAge = findViewById(R.id.edtAge);
        Spinner spnGender = findViewById(R.id.spnGender1);


        if (edtFname.getText().toString().trim().isEmpty()) {
            edtFname.setError("First name is required");
            edtFname.requestFocus();
            return false;
        }


        if (edtSurname.getText().toString().trim().isEmpty()) {
            edtSurname.setError("Surname is required");
            edtSurname.requestFocus();
            return false;
        }


        String sPhone = edtPhone.getText().toString().trim();
        if (sPhone.isEmpty() || sPhone.length() != 10 || !sPhone.matches("\\d+")) {
            edtPhone.setError("Valid phone number is required (10 digits)");
            edtPhone.requestFocus();
            return false;
        }


        String sAge = edtAge.getText().toString().trim();
        if (sAge.isEmpty() || Integer.parseInt(sAge) <= 0) {
            edtAge.setError("Valid age is required");
            edtAge.requestFocus();
            return false;
        }


        if (spnGender.getSelectedItemPosition() == 0) {
            TextView errorText = (TextView) spnGender.getSelectedView();
            errorText.setError("Gender is required");
            return false;
        }





        return true;




    }


}
