package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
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

import java.util.HashMap;
import java.util.Map;

public class LogInPage extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnContinue1;
    private TextView txtSignUp1;
    private RadioGroup userTypeRadioGroup;
    private boolean isValidEmail(String sEmail) {
        if (sEmail.isEmpty()) {
            edtEmail.setError("Email field cannot be empty");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(sEmail).matches()) {
            edtEmail.setError("Invalid email format");
            return false;
        }

        String sDomain = sEmail.substring(sEmail.lastIndexOf('@') + 1);
        if (!isValidDomain(sDomain)) {
            edtEmail.setError("Invalid email domain");
            return false;
        }

        return true;
    }

    private boolean isValidDomain(String sDomain) {
        String[] arrDomains = {"gmail.com", "yahoo.com", "outlook.com"};
        for (String sD : arrDomains) {
            if (sDomain.equalsIgnoreCase(sD)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_in_page);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnContinue1 = findViewById(R.id.btnContinue1);
        txtSignUp1 = findViewById(R.id.txtSignUp1);
        userTypeRadioGroup = findViewById(R.id.userTypeRadioGroup);

        btnContinue1.setOnClickListener(view -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (!isValidEmail(email) || password.isEmpty()) {
                Toast.makeText(LogInPage.this, "Please enter a valid email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedId = userTypeRadioGroup.getCheckedRadioButtonId();
            String role;
            if (selectedId == R.id.radioCustomer) {
                role = "Customer";
            } else if (selectedId == R.id.radioStaff) {
                role = "Staff";
            } else {
                Toast.makeText(LogInPage.this, "Please select a role", Toast.LENGTH_SHORT).show();
                return;
            }

            StringRequest stringRequest = new StringRequest(Request.Method.POST, "https://lamp.ms.wits.ac.za/home/s2840850/login.php",
                    response -> {
                        if (response.equalsIgnoreCase("Login successful")) {
                            Toast.makeText(LogInPage.this, "Login successful", Toast.LENGTH_SHORT).show();
                            if (role.equals("Customer")) {
                                startActivity(new Intent(LogInPage.this, FirstCustomerPage.class));
                            } else {
                                startActivity(new Intent(LogInPage.this, addodders_staff.class));
                            }
                        } else {
                            Toast.makeText(LogInPage.this, response, Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(LogInPage.this, "Login failed: " + error.getMessage(), Toast.LENGTH_SHORT).show()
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

            RequestQueue queue = Volley.newRequestQueue(LogInPage.this);
            queue.add(stringRequest);
        });

        txtSignUp1.setOnClickListener(view -> {
            Intent i = new Intent(LogInPage.this, SignUp.class);
            startActivity(i);
        });
    }


}
