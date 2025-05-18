package com.example.dijotracker;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SignUp extends AppCompatActivity {

    private EditText etFirstName, etSurname, etPhone, etAge, etEmail, etPassword1, etPassword2;
    private Spinner spnGender;
    private Button btnCreate;

    private static final String TAG = "SignUp";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up); // Use correct layout file

        // Initialize views from both layout files
        etFirstName = findViewById(R.id.edtFName);
        etSurname = findViewById(R.id.edtSurname);
        etPhone = findViewById(R.id.edtPhone);
        etAge = findViewById(R.id.edtAge);
        spnGender = findViewById(R.id.spnGender1);

        etEmail = findViewById(R.id.edtEmail);        // from CreateAccountPage
        etPassword1 = findViewById(R.id.edtPassword1);  // from CreateAccountPage
        etPassword2 = findViewById(R.id.edtPassword2);  // from CreateAccountPage

        btnCreate = findViewById(R.id.btnCreate);       // use provided Create button

        btnCreate.setOnClickListener(view -> {
            String firstName = etFirstName.getText().toString().trim();
            String surname = etSurname.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String age = etAge.getText().toString().trim();
            String gender = spnGender.getSelectedItem().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword1.getText().toString().trim();
            String confirmPassword = etPassword2.getText().toString().trim();

            if (firstName.isEmpty() || surname.isEmpty() || phone.isEmpty()
                    || age.isEmpty() || gender.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(SignUp.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else if (!password.equals(confirmPassword)) {
                Toast.makeText(SignUp.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            } else {
                submitUserProfile(firstName, surname, phone, age, gender, email, password);
            }
        });
    }

    private void submitUserProfile(String firstName, String surname, String phone, String age, String gender, String email, String password) {
        String url = "https://lamp.ms.wits.ac.za/~s2840850/customer_details.php";

        AsyncTask.execute(() -> {
            OkHttpClient client = new OkHttpClient();

            RequestBody requestBody = new FormBody.Builder()
                    .add("first_name", firstName)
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

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.i(TAG, "Success: " + responseData);
                    runOnUiThread(() -> Toast.makeText(SignUp.this, "Sign up successful!", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e(TAG, "Server error: " + response);
                    runOnUiThread(() -> Toast.makeText(SignUp.this, "Sign up failed!", Toast.LENGTH_SHORT).show());
                }
            } catch (IOException e) {
                Log.e(TAG, "Network error", e);
                runOnUiThread(() -> Toast.makeText(SignUp.this, "Network error", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
