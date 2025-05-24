package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.regex.Pattern;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class PasswordCreation extends AppCompatActivity {

    private EditText edtEmail, edtPassword1, edtPassword2;
    private TextView txtPassFeedback;
    private String fname, lname, age, gender, phone, role;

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

        Intent intent = getIntent();
        fname = intent.getStringExtra("fname");
        lname = intent.getStringExtra("lname");
        age = intent.getStringExtra("age");
        gender = intent.getStringExtra("gender");
        phone = intent.getStringExtra("phone");
        role = intent.getStringExtra("role");

        edtEmail = findViewById(R.id.edtEmail1);
        edtPassword1 = findViewById(R.id.edtPassword1);
        edtPassword2 = findViewById(R.id.edtPassword2);
        txtPassFeedback = findViewById(R.id.txtPassFeedback);

        Button btnBack3 = findViewById(R.id.btnBack3);
        Button btnSignUp = findViewById(R.id.btnCreate); // Only one button now

        // Password strength feedback
        edtPassword1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String feedback = getPasswordFeedback(s.toString());
                if (feedback.equals("Password meets all requirements")) {
                    txtPassFeedback.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    txtPassFeedback.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
                txtPassFeedback.setText(feedback);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnBack3.setOnClickListener(view -> {
            startActivity(new Intent(PasswordCreation.this, SignUp.class));
        });

        btnSignUp.setOnClickListener(view -> {
            String email = edtEmail.getText().toString().trim();
            String password1 = edtPassword1.getText().toString().trim();
            String password2 = edtPassword2.getText().toString().trim();

            if (!validateInputs(email, password1, password2)) return;

            if ("Staff".equalsIgnoreCase(role)) {
                sendDataToServer(fname, lname, age, gender, phone, email, password1);
            } else if ("Customer".equalsIgnoreCase(role)) {
                sendCustomerDataToServer(fname, lname, age, gender, phone, email, password1);
            } else {
                Toast.makeText(this, "Unknown user role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInputs(String email, String pass1, String pass2) {
        if (email.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!pass1.equals(pass2)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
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

    private void sendDataToServer(String fname, String lname, String age, String gender, String phone, String email, String password) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/signup.php";

        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();
            RequestBody formBody = new FormBody.Builder()
                    .add("fname", fname).add("lname", lname).add("age", age)
                    .add("gender", gender).add("phone", phone)
                    .add("email", email).add("password", password).build();

            Request request = new Request.Builder().url(url).post(formBody).build();
            try (Response response = client.newCall(request).execute()) {
                String result = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(result);
                        if (json.optBoolean("success", false)) {
                            Toast.makeText(PasswordCreation.this, json.optString("message", "Success"), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(PasswordCreation.this, "Failed: " + json.optString("message", "Error"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(PasswordCreation.this, "Response parsing error", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(PasswordCreation.this, "Network error", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void sendCustomerDataToServer(String fname, String lname, String age, String gender, String phone, String email, String password) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/signup2.php";

        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();
            RequestBody formBody = new FormBody.Builder()
                    .add("fname", fname).add("lname", lname).add("age", age)
                    .add("gender", gender).add("phone", phone)
                    .add("email", email).add("password", password).build();

            Request request = new Request.Builder().url(url).post(formBody).build();
            try (Response response = client.newCall(request).execute()) {
                String result = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(result);
                        if (json.optBoolean("success", false)) {
                            Toast.makeText(PasswordCreation.this, json.optString("message", "Success"), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(PasswordCreation.this, "Failed: " + json.optString("message", "Error"), Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(PasswordCreation.this, "Invalid response format", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(PasswordCreation.this, "Network error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
