package com.example.dijotracker;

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

    private String currentStatus;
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

        // Retrieve order details from intent extras
        customerName = getIntent().getStringExtra("orderCustomerName");
        customerID = getIntent().getStringExtra("orderCustomerID");
        orderType = getIntent().getStringExtra("orderType");
        orderTime = getIntent().getStringExtra("orderTime");
        currentStatus = getIntent().getStringExtra("orderStatus");

        // Default status to "Pending" if missing
        if (currentStatus == null || currentStatus.isEmpty()) {
            currentStatus = "Pending";
        }

        // Display order info with current status
        updateOrderInfoText();

        // Pre-select the radio button corresponding to current status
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
            default:
                // If status is unexpected, default to Pending
                radioPending.setChecked(true);
                currentStatus = "Pending";
                break;
        }

        // If order already collected, disable controls to prevent updates
        if ("Collected".equals(currentStatus)) {
            disableStatusControls();
        }

        // Set up button click listener to update status
        btnUpdateStatus.setOnClickListener(v -> {
            int selectedId = radioGroupStatus.getCheckedRadioButtonId();

            String newStatus = null;
            if (selectedId == R.id.radioPending) {
                newStatus = "Pending";
            } else if (selectedId == R.id.radioReady) {
                newStatus = "Ready";
            } else if (selectedId == R.id.radioCollected) {
                newStatus = "Collected";
            }

            if (newStatus == null || newStatus.isEmpty()) {
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newStatus.equals(currentStatus)) {
                Toast.makeText(this, "Status is already " + currentStatus, Toast.LENGTH_SHORT).show();
                return;
            }

            currentStatus = newStatus;
            updateOrderInfoText();
            updateStatusInDatabase(customerID, newStatus);

            if ("Collected".equals(newStatus)) {
                disableStatusControls();
            }
        });

        // Back button just finishes the activity
        Button buttonBack = findViewById(R.id.button_back);
        buttonBack.setOnClickListener(view -> finish());
    }

    private void updateOrderInfoText() {
        String infoText = String.format(
                "Customer: %s\nOrder Type: %s\nOrder Time: %s\nCurrent Status: %s",
                customerName != null ? customerName : "Unknown",
                orderType != null ? orderType : "Unknown",
                orderTime != null ? orderTime : "Unknown",
                currentStatus
        );
        tvOrderInfo.setText(infoText);

        int textColorRes = "Collected".equals(currentStatus) ? android.R.color.darker_gray : android.R.color.black;
        tvOrderInfo.setTextColor(getResources().getColor(textColorRes));
    }

    private void disableStatusControls() {
        radioPending.setEnabled(false);
        radioReady.setEnabled(false);
        radioCollected.setEnabled(false);
        btnUpdateStatus.setEnabled(false);

        int greyColor = getResources().getColor(android.R.color.darker_gray);
        radioPending.setTextColor(greyColor);
        radioReady.setTextColor(greyColor);
        radioCollected.setTextColor(greyColor);
    }

    private void updateStatusInDatabase(String customerID, String newStatus) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/update_order_status.php";

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest postRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(OrderStatusActivity.this, response.trim(), Toast.LENGTH_LONG).show();
                },
                error -> {
                    Toast.makeText(OrderStatusActivity.this, "Failed to update status: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("customerID", customerID);
                params.put("status", newStatus);
                return params;
            }//j
        };

        queue.add(postRequest);
    }
}
