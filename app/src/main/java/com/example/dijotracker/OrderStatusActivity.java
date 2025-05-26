package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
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

public class OrderStatusActivity extends AppCompatActivity {

    private TextView tvOrderInfo;
    private RadioGroup radioGroupStatus;
    private RadioButton radioPending, radioReady, radioCollected;
    private Button btnUpdateStatus;

    // Store status locally
    private String currentStatus;

    // Order info variables
    private String customerName, orderType, orderTime, customerID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_status);

        // Initialize views
        tvOrderInfo = findViewById(R.id.tvOrderInfo);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);
        radioPending = findViewById(R.id.radioPending);
        radioReady = findViewById(R.id.radioReady);
        radioCollected = findViewById(R.id.radioCollected);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);

        // Get order data from Intent extras
        customerName = getIntent().getStringExtra("orderCustomerName");
        customerID = getIntent().getStringExtra("orderCustomerID");
        orderType = getIntent().getStringExtra("orderType");
        orderTime = getIntent().getStringExtra("orderTime");
        currentStatus = getIntent().getStringExtra("orderStatus");

        // Default status if none provided
        if (currentStatus == null || currentStatus.isEmpty()) {
            currentStatus = "Pending";
        }

        // Display order info
        updateOrderInfoText();

        // Pre-select radio button based on current status
        switch (currentStatus) {
            case "Pending":
                radioPending.setChecked(true);
                break;
            case "Ready":
                radioReady.setChecked(true);
                break;
            case "Collected":
                radioCollected.setChecked(true);
                break;
        }

        // Disable controls if already collected
        if ("Collected".equals(currentStatus)) {
            disableStatusControls();
        }

        // Handle update button click
        btnUpdateStatus.setOnClickListener(v -> {
            int selectedId = radioGroupStatus.getCheckedRadioButtonId();
            String newStatus = "";

            if (selectedId == R.id.radioPending) {
                newStatus = "Pending";
            } else if (selectedId == R.id.radioReady) {
                newStatus = "Ready";
            } else if (selectedId == R.id.radioCollected) {
                newStatus = "Collected";
            }

            if (!newStatus.isEmpty()) {
                currentStatus = newStatus;
                updateOrderInfoText();

                // Update in database and show PHP response in Toast
                updateStatusInDatabase(customerID, newStatus);

                if ("Collected".equals(newStatus)) {
                    disableStatusControls();
                }
            } else {
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show();
            }
        });

        Button button_back= findViewById(R.id.button_back);
        button_back.setOnClickListener(view -> {
            Intent i = new Intent(OrderStatusActivity.this, OrdersListActivity.class);
            startActivity(i);
            finish();
        });
    }

    private void updateOrderInfoText() {
        String infoText =
                "Customer: " + (customerName != null ? customerName : "Unknown") + "\n" +
                        "Order Type: " + (orderType != null ? orderType : "Unknown") + "\n" +
                        "Order Time: " + (orderTime != null ? orderTime : "Unknown") + "\n" +
                        "Current Status: " + currentStatus;

        tvOrderInfo.setText(infoText);

        // If collected, change text color to grey
        if ("Collected".equals(currentStatus)) {
            tvOrderInfo.setTextColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            tvOrderInfo.setTextColor(getResources().getColor(android.R.color.black));
        }
    }

    private void disableStatusControls() {
        radioPending.setEnabled(false);
        radioReady.setEnabled(false);
        radioCollected.setEnabled(false);
        btnUpdateStatus.setEnabled(false);

        // Set radio button text to grey
        radioPending.setTextColor(getResources().getColor(android.R.color.darker_gray));
        radioReady.setTextColor(getResources().getColor(android.R.color.darker_gray));
        radioCollected.setTextColor(getResources().getColor(android.R.color.darker_gray));
    }

    private void updateStatusInDatabase(String customerID, String newStatus) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/update_order_status.php";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    // Show exact response from PHP in Toast
                    Toast.makeText(OrderStatusActivity.this, response.trim(), Toast.LENGTH_LONG).show();
                },
                error -> {
                    Toast.makeText(OrderStatusActivity.this, "Failed to update database: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("customerID", customerID);
                params.put("status", newStatus);
                return params;
            }
        };

        queue.add(postRequest);
    }
}
