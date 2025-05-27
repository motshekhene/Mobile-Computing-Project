package com.example.dijotracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LogInPage extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private RadioGroup userTypeRadioGroup;
    private Button btnContinue1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_in_page);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        userTypeRadioGroup = findViewById(R.id.userTypeRadioGroup);
        btnContinue1 = findViewById(R.id.btnContinue1);

        btnContinue1.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            int selectedId = userTypeRadioGroup.getCheckedRadioButtonId();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedId == -1) {
                Toast.makeText(this, "Please select user type", Toast.LENGTH_SHORT).show();
                return;
            }

            String role = (selectedId == R.id.radioCustomer) ? "Customer" : "Staff";
            loginUser(email, password, role);
        });

        TextView txtSignUp1 = findViewById(R.id.txtSignUp1);
        txtSignUp1.setOnClickListener(view -> {
            // Don't pass role from here anymore; let SignUp handle it
            Intent i = new Intent(LogInPage.this, SignUp.class);
            startActivity(i);
        });
    }

    private void loginUser(String email, String password, String role) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/login.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        Log.d("Server Response", response);
                        JSONObject json = new JSONObject(response);

                        if (json.has("error")) {
                            Toast.makeText(LogInPage.this, json.getString("error"), Toast.LENGTH_SHORT).show();
                        } else if (json.has("status") && json.getString("status").equals("success")) {
                            String userId = json.getString("id");

                            // Save role and ID to SharedPreferences
                            SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("role", role.toLowerCase()); // "customer" or "staff"
                            if (role.equalsIgnoreCase("Customer")) {
                                editor.putString("customer_id", userId);
                            } else {
                                editor.putString("staff_id", userId);
                            }
                            editor.apply();

                            // Navigate to appropriate home screen
                            Intent intent;
                            if (role.equalsIgnoreCase("Customer")) {
                                intent = new Intent(LogInPage.this, FirstCustomerPage.class);
                                intent.putExtra("Cus_Id", userId);
                            } else {
                                intent = new Intent(LogInPage.this, FirstStaffPage.class);
                                intent.putExtra("Staff_Id", userId);
                            }
                            startActivity(intent);
                        } else {
                            Toast.makeText(LogInPage.this, "Unexpected response from server", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(LogInPage.this, "JSON Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(LogInPage.this, "Login request failed: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", password);
                params.put("role", role);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }
}
