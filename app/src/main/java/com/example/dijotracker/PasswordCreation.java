package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Random;
import java.util.regex.Pattern;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PasswordCreation extends AppCompatActivity {

    private EditText edtEmail, edtPassword1, edtPassword2, edtOTP;
    private TextView txtPassFeedback;
    private String fname, lname, gender, phone, role;
    private int age;
    private int restaurantId = -1;
    private Button btnSendOTP, btnConfirmOTP;
    private String sOTP = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {





        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_password_creation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get Intent data
        Intent intent = getIntent();
        fname = intent.getStringExtra("fname");
        lname = intent.getStringExtra("lname");
        age = intent.getIntExtra("age", -1);
        gender = intent.getStringExtra("gender");
        phone = intent.getStringExtra("phone");
        role = intent.getStringExtra("role");
        restaurantId = intent.getIntExtra("restaurantId", -1);

        // UI elements
        edtOTP = findViewById(R.id.edtOTP);
        edtEmail = findViewById(R.id.edtEmail1);
        edtPassword1 = findViewById(R.id.edtPassword1);
        edtPassword2 = findViewById(R.id.edtPassword2);
        edtOTP = findViewById(R.id.edtOTP);
        txtPassFeedback = findViewById(R.id.txtPassFeedback);
        btnSendOTP = findViewById(R.id.btnSendOTP);
        btnConfirmOTP = findViewById(R.id.btnConirmOTP);
        Button btnSignUp = findViewById(R.id.btnCreate);
        Button btnSendOTP = findViewById(R.id.btnSendOTP);
        Button btnConfirmOTP = findViewById(R.id.btnConfirmOTP);

        // Hide password fields and confirm button initially
        edtPassword1.setVisibility(View.GONE);
        edtPassword2.setVisibility(View.GONE);
        btnConfirmOTP.setVisibility(View.GONE);

        // Password feedback logic
        edtPassword1.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String feedback = getPasswordFeedback(s.toString());
                txtPassFeedback.setVisibility(View.VISIBLE);
                if (feedback.equals("Password meets all requirements")) {
                    txtPassFeedback.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    txtPassFeedback.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
                txtPassFeedback.setText(feedback);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Send OTP
        btnSendOTP.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            if (email.isEmpty()) {
                Snackbar.make(findViewById(R.id.main), "Please enter your email", Snackbar.LENGTH_LONG).show();
                return;
            }

            generatedOTP = generateOTP();
            sendOtpEmail(email, generatedOTP);
            Toast.makeText(getApplicationContext(), "OTP sent to your email!", Toast.LENGTH_SHORT).show();
        });

        // Confirm OTP
        btnConfirmOTP.setOnClickListener(v -> {
            String userOTP = edtOTP.getText().toString().trim();
            if (userOTP.equals(generatedOTP)) {
                Toast.makeText(getApplicationContext(), "OTP confirmed!", Toast.LENGTH_SHORT).show();
                edtPassword1.setVisibility(View.VISIBLE);
                edtPassword2.setVisibility(View.VISIBLE);
                txtPassFeedback.setVisibility(View.VISIBLE);
            } else {
                Snackbar.make(findViewById(R.id.main), "Incorrect OTP. Try again.", Snackbar.LENGTH_LONG).show();
            }
        });

        // Sign up button
        btnSignUp.setOnClickListener(view -> {
            String email = edtEmail.getText().toString().trim();
            String password1 = edtPassword1.getText().toString().trim();
            String password2 = edtPassword2.getText().toString().trim();

            if (!validateInputs(email, password1, password2)) return;

            if ("Staff".equalsIgnoreCase(role)) {
                sendDataToServer(fname, lname, age, gender, phone, email, password1, restaurantId);
            } else if ("Customer".equalsIgnoreCase(role)) {
                sendCustomerDataToServer(fname, lname, age, gender, phone, email, password1);
            } else {
                Snackbar.make(findViewById(R.id.main), "Unknown user role", Snackbar.LENGTH_LONG).show();
            }
        });

        // Generate OTP on Send button
        btnSendOTP.setOnClickListener(v -> {
            sOTP = String.format("%05d", new Random().nextInt(100000));
            sendOtpEmail(sOTP);
            btnConfirmOTP.setVisibility(View.VISIBLE);
            Toast.makeText(getApplicationContext(), "OTP Sent!", Toast.LENGTH_SHORT).show();
        });

        // Confirm OTP
        btnConfirmOTP.setOnClickListener(v -> {
            String enteredOtp = edtOTP.getText().toString().trim();
            if (enteredOtp.equals(sOTP)) {
                edtPassword1.setVisibility(View.VISIBLE);
                edtPassword2.setVisibility(View.VISIBLE);
                btnConfirmOTP.setVisibility(View.GONE);
                Toast.makeText(getApplicationContext(), "OTP Verified", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getApplicationContext(), "Incorrect OTP", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInputs(String email, String pass1, String pass2) {
        if (email.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
            Snackbar.make(findViewById(R.id.main), "Please fill all fields", Snackbar.LENGTH_LONG).show();
            return false;
        }

        if (!pass1.equals(pass2)) {
            Snackbar.make(findViewById(R.id.main), "Passwords do not match", Snackbar.LENGTH_LONG).show();
            return false;
        }

        String passFeedback = getPasswordFeedback(pass1);
        if (!passFeedback.equals("Password meets all requirements")) {
            edtPassword1.setError("Please fix password issues.");
            return false;
        }

        return true;
    }

    private String getPasswordFeedback(String password) {
        StringBuilder feedback = new StringBuilder();

        if (password.length() < 8) feedback.append("• At least 8 characters\n");
        if (!Pattern.compile("[A-Z]").matcher(password).find()) feedback.append("• At least one uppercase letter\n");
        if (!Pattern.compile("[a-z]").matcher(password).find()) feedback.append("• At least one lowercase letter\n");
        if (!Pattern.compile("\\d").matcher(password).find()) feedback.append("• At least one digit\n");
        if (!Pattern.compile("[^a-zA-Z0-9]").matcher(password).find()) feedback.append("• At least one special character\n");

        return feedback.length() == 0 ? "Password meets all requirements" :
                "Password must contain:\n" + feedback.toString().trim();
    }

    private void sendDataToServer(String fname, String lname, int age, String gender, String phone, String email, String password, int restaurantId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/signup.php";

        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();

            FormBody.Builder formBuilder = new FormBody.Builder()
                    .add("fname", fname)
                    .add("lname", lname)
                    .add("age", String.valueOf(age))
                    .add("gender", gender)
                    .add("phone", phone)
                    .add("email", email)
                    .add("password", password);

            if (restaurantId != -1) {
                formBuilder.add("restaurant_id", String.valueOf(restaurantId));
            }

            RequestBody formBody = formBuilder.build();

            Request request = new Request.Builder().url(url).post(formBody).build();

            try (Response response = client.newCall(request).execute()) {
                String result = response.body().string();

                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(result);
                        if (json.optBoolean("success", false)) {
                            Snackbar.make(findViewById(R.id.main), json.optString("message", "Success"), Snackbar.LENGTH_LONG).show();
                            startActivity(new Intent(PasswordCreation.this, LogInPage.class));
                            finish();
                        } else {
                            Snackbar.make(findViewById(R.id.main), "Failed: " + json.optString("message", "Error"), Snackbar.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Snackbar.make(findViewById(R.id.main), "Invalid response format", Snackbar.LENGTH_LONG).show();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(() -> Snackbar.make(findViewById(R.id.main), "Network error: " + e.getMessage(), Snackbar.LENGTH_LONG).show());
            }
        }).start();
    }

    private void sendCustomerDataToServer(String fname, String lname, int age, String gender, String phone, String email, String password) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/signup2.php";

        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();
            RequestBody formBody = new FormBody.Builder()
                    .add("fname", fname)
                    .add("lname", lname)
                    .add("age", String.valueOf(age))
                    .add("gender", gender)
                    .add("phone", phone)
                    .add("email", email)
                    .add("password", password).build();

            Request request = new Request.Builder().url(url).post(formBody).build();

            try (Response response = client.newCall(request).execute()) {
                String result = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(result);
                        if (json.optBoolean("success", false)) {
                            Snackbar.make(findViewById(R.id.main), json.optString("message", "Success"), Snackbar.LENGTH_LONG).show();
                            startActivity(new Intent(PasswordCreation.this, LogInPage.class));
                            finish();
                        } else {
                            Snackbar.make(findViewById(R.id.main), "Failed: " + json.optString("message", "Error"), Snackbar.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Snackbar.make(findViewById(R.id.main), "Invalid response format", Snackbar.LENGTH_LONG).show();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(() -> Snackbar.make(findViewById(R.id.main), "Network error: " + e.getMessage(), Snackbar.LENGTH_LONG).show());
            }
        }).start();
    }

    private void sendOtpEmail(String email, String otp) {
        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();

            RequestBody formBody = new FormBody.Builder()
                    .add("email", email)
                    .add("message", "Your verification code is: " + otp)
                    .build();

            Request request = new Request.Builder()
                    .url("https://lamp.ms.wits.ac.za/home/s2840850/send_otp.php")
                    .post(formBody)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    runOnUiThread(() ->
                            Snackbar.make(findViewById(R.id.main), "Failed to send OTP email", Snackbar.LENGTH_LONG).show()
                    );
                } else {
                    // Optional: You can parse the response if your PHP returns JSON indicating success
                    String resp = response.body().string();
                    // You may check resp content here if you want
                }
            } catch (IOException e) {
                runOnUiThread(() ->
                        Snackbar.make(findViewById(R.id.main), "Network error sending OTP: " + e.getMessage(), Snackbar.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private String generateOTP() {
        Random random = new Random();
        int otpInt = random.nextInt(100000); // 0 to 99999
        return String.format("%05d", otpInt); // Pad with zeros if necessary
    }
}
