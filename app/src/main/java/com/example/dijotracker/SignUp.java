package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUp extends AppCompatActivity {

    private EditText etFirstName, etSurname, etPhone, etAge;
    private Spinner spnGender,spRestuarant;
    private Button btnContinue;

    private RadioGroup radioGroupUserType;
    private RadioButton rbCustomer, rbStaff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        Deactivate();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        etFirstName = findViewById(R.id.edtFName);
        etSurname = findViewById(R.id.edtSurname);
        etPhone = findViewById(R.id.edtPhone);
        etAge = findViewById(R.id.edtAge);
        spnGender = findViewById(R.id.spnGender1);
        btnContinue = findViewById(R.id.btnContinue);
        spRestuarant = findViewById(R.id.spRestuarants);

        radioGroupUserType = findViewById(R.id.rdRole);
        rbCustomer = findViewById(R.id.rbCustomer);
        rbStaff = findViewById(R.id.rbStaff);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Male", "Female", "Other"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnGender.setAdapter(adapter);

        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"KFC", "Yamampela", "Kotalicious", "McDonald's", "Galitos", "Debonairs"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRestuarant.setAdapter(adapter);

        btnContinue.setOnClickListener(view -> {
            etPhone.setError(null);
            etAge.setError(null);

            String firstName = etFirstName.getText().toString().trim();
            String surname = etSurname.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String ageStr = etAge.getText().toString().trim();
            String gender = spnGender.getSelectedItem().toString().trim();

            if (firstName.isEmpty() || surname.isEmpty() || phone.isEmpty() || ageStr.isEmpty()) {
                if (firstName.isEmpty()) etFirstName.setError("Required");
                if (surname.isEmpty()) etSurname.setError("Required");
                if (phone.isEmpty()) etPhone.setError("Required");
                if (ageStr.isEmpty()) etAge.setError("Required");
                return;
            }

            boolean valid = true;

            if (!phone.matches("\\d{10}")) {
                etPhone.setError("Phone number must be exactly 10 digits");
                valid = false;
            }

            int age = 0;
            try {
                age = Integer.parseInt(ageStr);
                if (age < 13) {
                    etAge.setError("You must be at least 13 years old");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                etAge.setError("Please enter a valid age");
                valid = false;
            }

            // Check if a role is selected
            int selectedRoleId = radioGroupUserType.getCheckedRadioButtonId();
            if (selectedRoleId == -1) {
                Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
                return;
            }

            String role = (selectedRoleId == R.id.rbCustomer) ? "Customer" : "Staff";

            if (!valid) return;

            // Proceed to PasswordCreation
            Intent intent = new Intent(SignUp.this, PasswordCreation.class);
            intent.putExtra("fname", firstName);
            intent.putExtra("lname", surname);
            intent.putExtra("age", String.valueOf(age));
            intent.putExtra("gender", gender);
            intent.putExtra("phone", phone);
            intent.putExtra("role", role); // pass the selected role
            startActivity(intent);
        });

        Button btnBack2 = findViewById(R.id.btnBack2);
        btnBack2.setOnClickListener(view -> {
            Intent i = new Intent(SignUp.this, LogInPage.class);
            startActivity(i);
        });
    }

    private void Deactivate(){

        if (radioGroupUserType.getCheckedRadioButtonId() == 0){
            spRestuarant.setVisibility(View.GONE);
        }
        else if (radioGroupUserType.getCheckedRadioButtonId() == 1){
            spRestuarant.setVisibility(View.VISIBLE);
        }
    }
}
