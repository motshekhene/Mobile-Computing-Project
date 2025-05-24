package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUp extends AppCompatActivity {

    private EditText etFirstName, etSurname, etPhone, etAge;
    private Spinner spnGender;
    private Button btnContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        etFirstName = findViewById(R.id.edtFName);
        etSurname = findViewById(R.id.edtSurname);
        etPhone = findViewById(R.id.edtPhone);
        etAge = findViewById(R.id.edtAge);
        spnGender = findViewById(R.id.spnGender1);
        btnContinue = findViewById(R.id.btnContinue);

        // Setup gender spinner options
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Male", "Female", "Other"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnGender.setAdapter(adapter);

        btnContinue.setOnClickListener(view -> {
            String firstName = etFirstName.getText().toString().trim();
            String surname = etSurname.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String age = etAge.getText().toString().trim();
            String gender = spnGender.getSelectedItem().toString().trim();

        String sID = ""+ firstName.charAt(0)+ surname.charAt(0) + phone.charAt(0) + phone.charAt(1) + spnGender.getSelectedItem().toString().trim().charAt(0);
        Toast.makeText(SignUp.this, "Your ID is:" + sID + " .Take note of it and keep it safe.", Toast.LENGTH_SHORT).show();

            if (firstName.isEmpty() || surname.isEmpty() || phone.isEmpty() || age.isEmpty()) {
                Toast.makeText(SignUp.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {


                Intent intent = new Intent(SignUp.this, PasswordCreation.class);
                intent.putExtra("fname", firstName);
                intent.putExtra("lname", surname);
                intent.putExtra("age", age);
                intent.putExtra("gender", gender);
                intent.putExtra("phone", phone);
                startActivity(intent);
            }
        });
    }
}
