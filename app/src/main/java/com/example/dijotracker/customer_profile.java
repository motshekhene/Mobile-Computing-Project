package com.example.dijotracker;

import android.os.Bundle;
import android.util.Log;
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

public class customer_profile extends AppCompatActivity {

    private TextView customerId, customerName, customerLastName, customerAge, customerGender, customerPhone, customerEmail;
    private String customerIdValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        // Initialize views
        customerId = findViewById(R.id.customerId);
        customerName = findViewById(R.id.customerName);
        customerLastName = findViewById(R.id.customerLastName);
        customerAge = findViewById(R.id.customerAge);
        customerGender = findViewById(R.id.customerGender);
        customerPhone = findViewById(R.id.customerPhone);
        customerEmail = findViewById(R.id.customerEmail);

        // Assign intent extra to the class field (important fix)
        customerIdValue = getIntent().getStringExtra("Cus_Id");

        Log.d("CustomerProfile", "Received Cus_Id: " + customerIdValue);

        if (customerIdValue == null || customerIdValue.isEmpty()) {
            Toast.makeText(this, "Customer ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch profile info from server
        fetchCustomerProfile(customerIdValue);
    }

    private void fetchCustomerProfile(String cusId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/cus_profile.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("Server Response", response);
                    try {
                        JSONObject json = new JSONObject(response);

                        if (json.has("error")) {
                            Toast.makeText(customer_profile.this, json.getString("error"), Toast.LENGTH_SHORT).show();
                        } else {
                            // Populate TextViews with JSON data
                            customerId.setText(json.optString("Cus_Id", "N/A"));
                            customerName.setText(json.optString("Cus_Fname", "N/A"));
                            customerLastName.setText(json.optString("Cus_Lname", "N/A"));
                            customerAge.setText(json.optString("Cus_Age", "Unknown"));
                            customerGender.setText(json.optString("Cus_Gender", "Unknown"));
                            customerPhone.setText(json.optString("Cus_Phone", "No phone"));
                            customerEmail.setText(json.optString("Cus_Email", "No email"));
                        }
                    } catch (JSONException e) {
                        Log.e("JSON Error", "Parsing error: " + e.getMessage());
                        Toast.makeText(customer_profile.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Volley Error", "Error: " + error.getMessage());
                    Toast.makeText(customer_profile.this, "Request failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                // Send the Cus_Id as a POST parameter
                Map<String, String> params = new HashMap<>();
                params.put("Cus_Id", customerIdValue);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
