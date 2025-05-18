package com.example.dijotracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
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

import java.io.IOException;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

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
        EditText edtPassword = findViewById(R.id.edtPassword);
        EditText edtEmail = findViewById(R.id.edtEmail);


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

    private void showToastOnUiThread(String message) {
        runOnUiThread(() -> Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show());
    }

    EditText edtFname = findViewById(R.id.edtFName);
    EditText edtSurname = findViewById(R.id.edtSurname);
    EditText edtPhone = findViewById(R.id.edtPhone);
    EditText edtAge = findViewById(R.id.edtAge);
    Spinner spnGender = findViewById(R.id.spnGender1);
    EditText edtPassword = findViewById(R.id.edtPassword);
    EditText edtEmail = findViewById(R.id.edtEmail);

    String fname = edtFname.getText().toString();
    String surname = edtSurname.getText().toString();
    String phone = edtPhone.getText().toString();
    String age = edtAge.getText().toString();
    String gender = spnGender.getSelectedItem().toString();
    String password = edtPassword.getText().toString();
    String email = edtEmail.getText().toString();



    private void submitUserProfile(String fname, String surname, String phone, String age, String gender) {
            String url = "https://lamp.ms.wits.ac.za/~s2840850/customer_details.php" ;

            AsyncTask.execute(() -> {
                OkHttpClient client = new OkHttpClient();

                RequestBody requestBody = new FormBody.Builder()
                        .add("first_name", fname)
                        .add("surname", surname)
                        .add("age", age)
                        .add("gender", gender)
                        .add("phone_number", phone)
                        .add("email", email)
                        .add("password", password)
                        .build();

                Request request = new Request.Builder()
                        .url(url)
                        .post(requestBody)
                        .build();

                try {
                    Response response = client.newCall(request).execute();

                    if (response.isSuccessful()) {
                        String responseBody = response.body().string();
                        if (responseBody.equals("success")) {
                            showToastOnUiThread("Profile saved successfully");
                        } else if (responseBody.equals("exists")) {
                            showToastOnUiThread("Profile already exists");
                        } else {
                            showToastOnUiThread("Failed to save profile: " + responseBody);
                        }
                    } else {
                        showToastOnUiThread("Server error");
                    }

                } catch (IOException e) {
                    showToastOnUiThread("Network error");
                    e.printStackTrace();
                }
            });
        }



}
