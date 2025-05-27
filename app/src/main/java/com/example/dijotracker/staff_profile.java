package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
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

public class staff_profile extends AppCompatActivity {

    private TextView staffId, staffName, staffLastName, staffAge, staffGender, staffPhone, staffEmail;
    private Button btnBack;
    private String staffIdValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_profile);


        staffId = findViewById(R.id.staffId);
        staffName = findViewById(R.id.staffName);
        staffLastName = findViewById(R.id.staffLastName);
        staffAge = findViewById(R.id.staffAge);
        staffGender = findViewById(R.id.staffGender);
        staffPhone = findViewById(R.id.staffPhone);
        staffEmail = findViewById(R.id.staffEmail);

        btnBack = findViewById(R.id.btnBackStaffPro);
        btnBack.setOnClickListener(view -> {
            Intent i = new Intent(staff_profile.this, FirstStaffPage.class);
            startActivity(i);
        });


        staffIdValue = getIntent().getStringExtra("Staff_Id");
        Log.d("StaffProfile", "Received Staff_Id: " + staffIdValue);

        if (staffIdValue == null || staffIdValue.isEmpty()) {
            Toast.makeText(this, "Staff ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }


        staffId.setText(staffIdValue);


        fetchStaffProfile(staffIdValue);
    }

    private void fetchStaffProfile(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/staff_profile.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("Server Response", response);
                    try {
                        JSONObject json = new JSONObject(response);

                        if (json.has("error")) {
                            Toast.makeText(staff_profile.this, json.getString("error"), Toast.LENGTH_SHORT).show();
                        } else {


                            staffName.setText(json.optString("Staff_Fname", "N/A"));
                            staffLastName.setText(json.optString("Staff_Lname", "N/A"));
                            staffAge.setText(json.optString("Staff_Age", "Unknown"));
                            staffGender.setText(json.optString("Staff_Gender", "Unknown"));
                            staffPhone.setText(json.optString("Staff_Phone", "No phone"));
                            staffEmail.setText(json.optString("Staff_Email", "No email"));
                        }
                    } catch (JSONException e) {
                        Log.e("JSON Error", "Parsing error: " + e.getMessage());
                        Toast.makeText(staff_profile.this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("Volley Error", "Error: " + error.getMessage());
                    Toast.makeText(staff_profile.this, "Request failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();
                params.put("Staff_Id", staffId);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
