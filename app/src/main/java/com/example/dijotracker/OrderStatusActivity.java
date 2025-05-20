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

    private Order order;  // The actual order being updated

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

        // Get order info from Intent extras
        String customerName = getIntent().getStringExtra("orderCustomerName");
        String customerID = getIntent().getStringExtra("orderCustomerID");
        String orderType = getIntent().getStringExtra("orderType");
        String staffName = getIntent().getStringExtra("orderStaffName");
        String orderTime = getIntent().getStringExtra("orderTime");

        // Find the actual order in OrderStorage
        order = findOrder(customerName, customerID, orderType, staffName, orderTime);

        if (order == null) {
            Toast.makeText(this, "Order not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Show order info with current status (default "Pending" if none)
        String status = order.getStatus();
        if (status == null || status.isEmpty()) {
            status = "Pending";
            order.setStatus(status);
        }

        tvOrderInfo.setText(
                "Customer: " + order.getCustomerName() + "\n" +
                        "Order Type: " + order.getOrderType() + "\n" +
                        "Order Time: " + order.getOrderTime() + "\n" +
                        "Current Status: " + status
        );

        // Pre-select current status radio button
        switch (status) {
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

        // Disable controls immediately if status is already "Collected"
        if ("Collected".equals(status)) {
            disableStatusControls();
        }

        // Update button listener
        btnUpdateStatus.setOnClickListener(v -> {
            String newStatus = "";

            int selectedId = radioGroupStatus.getCheckedRadioButtonId();
            if (selectedId == R.id.radioPending) {
                newStatus = "Pending";
            } else if (selectedId == R.id.radioReady) {
                newStatus = "Ready";
            } else if (selectedId == R.id.radioCollected) {
                newStatus = "Collected";
            }

            if (!newStatus.isEmpty()) {
                order.setStatus(newStatus);
                Toast.makeText(this, "Status updated to: " + newStatus, Toast.LENGTH_SHORT).show();

                // Update the display text to reflect new status
                tvOrderInfo.setText(
                        "Customer: " + order.getCustomerName() + "\n" +
                                "Order Type: " + order.getOrderType() + "\n" +
                                "Order Time: " + order.getOrderTime() + "\n" +
                                "Current Status: " + newStatus
                );

                // Disable controls if status is now "Collected"
                if ("Collected".equals(newStatus)) {
                    disableStatusControls();
                }
            } else {
                Toast.makeText(this, "Please select a status", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper to find the order in shared storage matching all key info
    private Order findOrder(String customerName, String customerID, String orderType, String staffName, String orderTime) {
        for (Order o : OrderStorage.getOrders()) {
            if (o.getCustomerName().equals(customerName) &&
                    o.getCustomerID().equals(customerID) &&
                    o.getOrderType().equals(orderType) &&
                    o.getStaffName().equals(staffName) &&
                    o.getOrderTime().equals(orderTime)) {
                return o;
            }
        }
        return null;
    }

    // Disable radio buttons and update button so user can't change status anymore
    private void disableStatusControls() {
        radioPending.setEnabled(false);
        radioReady.setEnabled(false);
        radioCollected.setEnabled(false);
        btnUpdateStatus.setEnabled(false);
    }
}
