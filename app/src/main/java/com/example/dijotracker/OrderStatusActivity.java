package com.example.dijotracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class OrderStatusActivity extends AppCompatActivity {

    private TextView tvOrderInfo;
    private RadioGroup radioGroupStatus;
    private RadioButton radioPending, radioReady, radioCollected;
    private Button btnUpdateStatus;

    // Store status locally
    private String currentStatus;

    // Order info variables
    private String customerName, orderType, orderTime;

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
        String customerID = getIntent().getStringExtra("orderCustomerID"); // if needed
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
                Toast.makeText(this, "Status updated to: " + newStatus, Toast.LENGTH_SHORT).show();
                updateOrderInfoText();

                if ("Collected".equals(newStatus)) {
                    disableStatusControls();
                }
            } else {
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateOrderInfoText() {
        tvOrderInfo.setText(
                "Customer: " + (customerName != null ? customerName : "Unknown") + "\n" +
                        "Order Type: " + (orderType != null ? orderType : "Unknown") + "\n" +
                        "Order Time: " + (orderTime != null ? orderTime : "Unknown") + "\n" +
                        "Current Status: " + currentStatus
        );
    }

    private void disableStatusControls() {
        radioPending.setEnabled(false);
        radioReady.setEnabled(false);
        radioCollected.setEnabled(false);
        btnUpdateStatus.setEnabled(false);
    }
}
