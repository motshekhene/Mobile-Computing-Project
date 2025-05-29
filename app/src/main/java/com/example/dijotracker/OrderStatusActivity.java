package com.example.dijotracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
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

    private static final String TAG = "OrderStatusActivity";

    private TextView tvOrderInfo;
    private RadioGroup radioGroupStatus;
    private RadioButton radioPending, radioReady, radioCollected;
    private Button btnUpdateStatus;

    private String currentStatus;
    private String customerName, orderType, orderTime, customerID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        customerName = getIntent().getStringExtra("orderCustomerName");
        customerID = getIntent().getStringExtra("orderCustomerID");
        orderType = getIntent().getStringExtra("orderType");
        orderTime = getIntent().getStringExtra("orderTime");
        currentStatus = getIntent().getStringExtra("orderStatus");

        Log.d(TAG, "OrderStatusActivity launched. Intent extras: " + getIntent().getExtras());
        Log.d(TAG, "Received order data: " +
                "Name=" + customerName + ", ID=" + customerID + ", Type=" + orderType + ", Time=" + orderTime + ", Status=" + currentStatus);

        // Always load the layout (do NOT finish if collected)
        setContentView(R.layout.activity_order_status);

        // Initialize views
        tvOrderInfo = findViewById(R.id.tvOrderInfo);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);
        radioPending = findViewById(R.id.radioPending);
        radioReady = findViewById(R.id.radioReady);
        radioCollected = findViewById(R.id.radioCollected);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        Button button_back = findViewById(R.id.button_back);

        if (currentStatus == null || currentStatus.isEmpty()) {
            currentStatus = "Pending";
            Log.d(TAG, "No status provided. Defaulting to 'Pending'");
        }

        updateOrderInfoText();

        // Set the checked radio button based on current status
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

        // Enable or disable Collected radio based on current status
        if ("Ready".equals(currentStatus)) {
            radioCollected.setEnabled(true);
        } else {
            radioCollected.setEnabled(false);
        }

        // Disable all controls except back button if status is Collected
        if ("Collected".equals(currentStatus)) {
            disableStatusControls();
        }

        // Enable or disable Collected radio dynamically on radio button changes
        radioGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioReady) {
                radioCollected.setEnabled(true);
            } else if (checkedId == R.id.radioPending) {
                radioCollected.setEnabled(false);
                // Prevent jumping directly to Collected
                if (radioCollected.isChecked()) {
                    radioCollected.setChecked(false);
                }
            }
        });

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

            Log.d(TAG, "Selected new status: " + newStatus);

            // Prevent updating to Collected unless current status is Ready
            if ("Collected".equals(newStatus) && !"Ready".equals(currentStatus)) {
                Toast.makeText(this, "You must mark order as Ready before it can be Collected", Toast.LENGTH_SHORT).show();

                // Reset to the previous status radio button
                switch (currentStatus) {
                    case "Pending":
                        radioPending.setChecked(true);
                        break;
                    case "Ready":
                        radioReady.setChecked(true);
                        break;
                }
                return; // Stop here, do not update
            }

            if (!newStatus.isEmpty()) {
                currentStatus = newStatus;
                updateOrderInfoText();
                updateStatusInDatabase(customerID, newStatus);

                if ("Collected".equals(newStatus)) {
                    disableStatusControls();
                }
            } else {
                Log.w(TAG, "No status selected when update button clicked.");
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show();
            }
        });

        button_back.setOnClickListener(v -> {
            Log.d(TAG, "Back button pressed. Going to OrdersListActivity.");
            Intent intent = new Intent(OrderStatusActivity.this, OrdersListActivity.class);
            startActivity(intent);
            finish(); // Optional: closes the current activity so it doesn't stay in the back stack
        });

    }

    private void updateOrderInfoText() {
        Log.d(TAG, "Updating order info display for status: " + currentStatus);

        tvOrderInfo.setText(
                "Customer: " + (customerName != null ? customerName : "Unknown") + "\n" +
                        "Order Type: " + (orderType != null ? orderType : "Unknown") + "\n" +
                        "Order Time: " + (orderTime != null ? orderTime : "Unknown") + "\n" +
                        "Current Status: " + currentStatus
        );

        tvOrderInfo.setTextColor("Collected".equals(currentStatus) ? Color.GRAY : Color.BLACK);
    }

    private void disableStatusControls() {
        Log.d(TAG, "Disabling status controls.");
        radioPending.setEnabled(false);
        radioReady.setEnabled(false);
        radioCollected.setEnabled(false);
        btnUpdateStatus.setEnabled(false);
        tvOrderInfo.setTextColor(Color.GRAY);
    }

    private void updateStatusInDatabase(String customerID, String newStatus) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/update_order_status.php";
        Log.d(TAG, "Sending status update to database for customerID=" + customerID + " with newStatus=" + newStatus);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d(TAG, "Database update response: " + response.trim());
                    Toast.makeText(OrderStatusActivity.this, response.trim(), Toast.LENGTH_LONG).show();

                    if ("Collected".equals(newStatus)) {
                        setResult(RESULT_OK);
                        finish();
                    }
                },
                error -> {
                    Log.e(TAG, "Error updating database: " + error.getMessage(), error);
                    Toast.makeText(OrderStatusActivity.this, "Failed to update database: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Log.d(TAG, "Preparing POST parameters...");
                Map<String, String> params = new HashMap<>();
                params.put("customerID", customerID);
                params.put("status", newStatus);
                return params;
            }
        };

        queue.add(postRequest);
    }
}
