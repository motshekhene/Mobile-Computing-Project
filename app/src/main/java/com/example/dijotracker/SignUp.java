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
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SignUp extends AppCompatActivity {

    private EditText etFirstName, etSurname, etPhone, etAge;
    private Spinner spnGender, spRestuarant;
    private Button btnContinue;
    private RadioGroup rdRole;
    private RadioButton rbCustomer, rbStaff;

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
        spRestuarant = findViewById(R.id.spRestuarants);
        rdRole = findViewById(R.id.rdRole);
        rbCustomer = findViewById(R.id.rbCustomer);
        rbStaff = findViewById(R.id.rbStaff);

        // Gender Spinner
        String[] genders = new String[]{"Select Gender", "Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = getCustomSpinnerAdapter(genders);
        spnGender.setAdapter(genderAdapter);
        spnGender.setSelection(0);

        // Restaurant Spinner
        String[] restaurants = new String[]{"Select Restaurant", "KFC", "Yamampela", "Kotalicious", "McDonald's", "Galitos", "Debonairs"};
        ArrayAdapter<String> restaurantAdapter = getCustomSpinnerAdapter(restaurants);
        spRestuarant.setAdapter(restaurantAdapter);
        spRestuarant.setSelection(0);

        // Hide initially
        spRestuarant.setVisibility(View.GONE);

        rdRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbCustomer) {
                spRestuarant.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbStaff) {
                spRestuarant.setVisibility(View.VISIBLE);
            }
        });

        btnContinue.setOnClickListener(view -> {
            clearErrors();

            String firstName = etFirstName.getText().toString().trim();
            String surname = etSurname.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String ageStr = etAge.getText().toString().trim();
            String gender = spnGender.getSelectedItem().toString().trim();

            boolean valid = true;

            // Validate required fields
            if (firstName.isEmpty()) {
                etFirstName.setError("Required");
                etFirstName.requestFocus();
                valid = false;
            }

            if (surname.isEmpty()) {
                etSurname.setError("Required");
                if (valid) etSurname.requestFocus();
                valid = false;
            }

            if (phone.isEmpty()) {
                etPhone.setError("Required");
                if (valid) etPhone.requestFocus();
                valid = false;
            } else if (!phone.matches("\\d{10}")) {
                etPhone.setError("Phone must be 10 digits");
                if (valid) etPhone.requestFocus();
                valid = false;
            }

            int age = -1;
            if (ageStr.isEmpty()) {
                etAge.setError("Required");
                if (valid) etAge.requestFocus();
                valid = false;
            } else {
                try {
                    age = Integer.parseInt(ageStr);
                    if (age < 13) {
                        etAge.setError("You must be at least 13");
                        if (valid) etAge.requestFocus();
                        valid = false;
                    } else if (age > 100) {
                        etAge.setError("Invalid age");
                        if (valid) etAge.requestFocus();
                        valid = false;
                    }
                } catch (NumberFormatException e) {
                    etAge.setError("Invalid number");
                    if (valid) etAge.requestFocus();
                    valid = false;
                }
            }

            // Gender validation
            if (spnGender.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
                if (valid) spnGender.requestFocus();
                valid = false;
            }

            // Role validation
            int selectedRoleId = rdRole.getCheckedRadioButtonId();
            if (selectedRoleId == -1) {
                Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
                valid = false;
            }

            // Restaurant validation if staff
            if (selectedRoleId == R.id.rbStaff) {
                if (spRestuarant.getSelectedItemPosition() == 0) {
                    Toast.makeText(this, "Please select a restaurant", Toast.LENGTH_SHORT).show();
                    if (valid) spRestuarant.requestFocus();
                    valid = false;
                }
            }

            if (!valid) return;

            String role = (selectedRoleId == R.id.rbCustomer) ? "Customer" : "Staff";

            // Get restaurantId if staff
            int restaurantId = -1;
            if (role.equals("Staff")) {
                String selectedRestaurant = spRestuarant.getSelectedItem().toString();
                restaurantId = getRestaurantIdByName(selectedRestaurant);
            }

            // Proceed to PasswordCreation
            Intent intent = new Intent(SignUp.this, PasswordCreation.class);
            intent.putExtra("fname", firstName);
            intent.putExtra("lname", surname);
            intent.putExtra("age", age);  // Pass age as int now
            intent.putExtra("gender", gender);
            intent.putExtra("phone", phone);
            intent.putExtra("role", role);

            if (role.equals("Staff")) {
                intent.putExtra("restaurantId", restaurantId);
            }

            startActivity(intent);

            Deactivate();
        });

        Button btnBack2 = findViewById(R.id.btnBack2);
        btnBack2.setOnClickListener(view -> {
            Intent i = new Intent(SignUp.this, LogInPage.class);
            startActivity(i);
        });
    }

    private ArrayAdapter<String> getCustomSpinnerAdapter(String[] items) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView tv = (TextView) view;
                tv.setTextColor(position == 0 ? getResources().getColor(android.R.color.darker_gray) :
                        getResources().getColor(android.R.color.black));
                return view;
            }

            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = (TextView) view;
                tv.setTextColor(position == 0 ? getResources().getColor(android.R.color.darker_gray) :
                        getResources().getColor(android.R.color.black));
                return view;
            }
        };
    }

    private void clearErrors() {
        etFirstName.setError(null);
        etSurname.setError(null);
        etPhone.setError(null);
        etAge.setError(null);
    }

    private void Deactivate() {
        if (rdRole.getCheckedRadioButtonId() == R.id.rbCustomer) {
            spRestuarant.setVisibility(View.GONE);
        } else if (rdRole.getCheckedRadioButtonId() == R.id.rbStaff) {
            spRestuarant.setVisibility(View.VISIBLE);
        }
    }

    private int getRestaurantIdByName(String restaurantName) {
        switch (restaurantName) {
            case "KFC": return 2;
            case "Yamampela": return 4;
            case "Kotalicious": return 5;
            case "McDonald's": return 3;
            case "Galitos": return 6;
            case "Debonairs": return 1;
            default: return -1; // unknown restaurant
        }
    }
}
