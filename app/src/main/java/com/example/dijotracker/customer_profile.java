package com.example.dijotracker;

import android.os.Bundle;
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
    public String scustomerId, scustomerName, scustomerLastName, scustomerAge, scustomerGender, scustomerPhone, scustomerEmail;
    private int customerIdValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        customerId = findViewById(R.id.customerId);
        customerName = findViewById(R.id.customerName);
        customerLastName = findViewById(R.id.customerLastName);
        customerAge = findViewById(R.id.customerAge);
        customerGender = findViewById(R.id.customerGender);
        customerPhone = findViewById(R.id.customerPhone);
        customerEmail = findViewById(R.id.customerEmail);

        // Get Cus_Id from intent
        customerIdValue = getIntent().getIntExtra("Cus_Id", -1);
        if (customerIdValue == -1) {
            Toast.makeText(this, "Customer ID missing", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch profile from server
        fetchCustomerProfile(customerIdValue);
        Display();
    }

    private void fetchCustomerProfile(int cusId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/cus_profile.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.has("error")) {
                            Toast.makeText(customer_profile.this, jsonResponse.getString("error"), Toast.LENGTH_SHORT).show();
                        } else {
                            // Update UI with data from server
                            scustomerId = String.valueOf(jsonResponse.getInt("Cus_Id"));
                            scustomerName = jsonResponse.getString("Cus_Fname");
                            scustomerAge = jsonResponse.getString("Cus_Lname");
                            scustomerGender = jsonResponse.getString("Cus_Gender");
                            scustomerPhone = jsonResponse.getString("Cus_Phone");
                            scustomerEmail = jsonResponse.getString("Cus_Email");



                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(customer_profile.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(customer_profile.this, "Request error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("Cus_Id", String.valueOf(cusId));  // pass customer ID
                return params;
            }
        };


        //k

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    private void Display(){
        customerId.setText(scustomerId);
        customerName.setText(scustomerName);
        customerLastName.setText(scustomerLastName);
        customerAge.setText(scustomerAge);
        customerGender.setText(scustomerGender);
        customerPhone.setText(scustomerPhone);
        customerEmail.setText(scustomerEmail);
    }
}
