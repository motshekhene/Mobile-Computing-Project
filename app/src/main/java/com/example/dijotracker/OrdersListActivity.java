package com.example.dijotracker;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OrdersListActivity extends AppCompatActivity implements OrderAdapter.OnOrderClickListener {

    private static final String TAG = "OrdersListActivity";

    private List<Order> ordersList = new ArrayList<>();
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private String staffId;
    private static final int REQUEST_CODE_ORDER_STATUS = 1001;
    private ProgressBar progressBar;

    private boolean isLaunchingOrderStatus = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() called");
        setContentView(R.layout.activity_orders_list);

        if (savedInstanceState != null) {
            isLaunchingOrderStatus = savedInstanceState.getBoolean("isLaunchingOrderStatus", false);
            Log.d(TAG, "Restored isLaunchingOrderStatus = " + isLaunchingOrderStatus);
        }

        staffId = getIntent().getStringExtra("Staff_Id");
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown";
            Log.w(TAG, "Staff ID not found in Intent extras.");
            Toast.makeText(this, "Staff ID not received! Please try again.", Toast.LENGTH_SHORT).show();
        } else {
            Log.d(TAG, "Retrieved Staff ID from Intent: " + staffId);
        }

        recyclerView = findViewById(R.id.rvOrdersCus);
        progressBar = findViewById(R.id.progressBar);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OrderAdapter(this, ordersList, this);
        recyclerView.setAdapter(adapter);
        recyclerView.setVisibility(View.VISIBLE);

        DividerItemDecoration divider = new DividerItemDecoration(this, DividerItemDecoration.VERTICAL);
        Drawable dividerDrawable = ContextCompat.getDrawable(this, R.drawable.recycler_divider);
        if (dividerDrawable != null) {
            divider.setDrawable(dividerDrawable);
            recyclerView.addItemDecoration(divider);
        } else {
            Log.w(TAG, "Divider drawable is null");
        }

        if (!staffId.equals("Unknown")) {
            fetchOrdersForStaff(staffId);
        }

        Button btnOrderBack = findViewById(R.id.btnOrderBack);
        btnOrderBack.setOnClickListener(view -> {
            Log.d(TAG, "Back button clicked. Navigating to AddOrdersStaff");
            Intent i = new Intent(OrdersListActivity.this, AddOrdersStaff.class);
            startActivity(i);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("isLaunchingOrderStatus", isLaunchingOrderStatus);
        Log.d(TAG, "Saved isLaunchingOrderStatus = " + isLaunchingOrderStatus);
    }

    private void fetchOrdersForStaff(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/view_orders_by_staff.php?staff_id=" + staffId;
        Log.d(TAG, "Fetching orders from: " + url);

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "API response received. Length: " + response.length());
                    ordersList.clear();

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject orderJson = response.getJSONObject(i);
                            Log.d(TAG, "Parsing order JSON at index " + i + ": " + orderJson.toString());

                            String customerID = orderJson.optString("Cus_id", "N/A");
                            String orderType = orderJson.optString("Order_type", "Unknown");
                            String orderTime = orderJson.optString("Ord_Time", "Unknown");
                            String staffIDFromJson = orderJson.optString("Staff_id", "Unknown");

                            String orderStatusRaw = orderJson.optString("Ord_Status");
                            String orderStatus = (orderStatusRaw == null || orderStatusRaw.isEmpty()) ? "Pending" : orderStatusRaw;

                            Order order = new Order(
                                    customerID,
                                    customerID,
                                    orderType,
                                    orderTime,
                                    orderStatus,
                                    staffIDFromJson
                            );
                            ordersList.add(order);
                        } catch (JSONException e) {
                            Log.e(TAG, "JSON parsing error at index " + i + ": " + e.getMessage());
                        }
                    }

                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    if (!ordersList.isEmpty()) {
                        adapter.notifyDataSetChanged();
                        recyclerView.invalidate();
                        Log.d(TAG, "Orders loaded into adapter.");
                    } else {
                        Log.w(TAG, "No orders found for staff ID: " + staffId);
                        Toast.makeText(this, "No orders found for this staff ID.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    Log.e(TAG, "Volley error: " + error.getMessage(), error);
                    Toast.makeText(this, "Failed to fetch orders. Please try again.", Toast.LENGTH_SHORT).show();
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonArrayRequest);
        Log.d(TAG, "Volley request added to queue.");
    }

    @Override
    public void onOrderClick(Order order) {
        Log.d(TAG, "Order clicked for customerID: " + order.getCustomerID());

        // Prevent rapid double-taps
        if (isLaunchingOrderStatus) {
            Log.d(TAG, "OrderStatusActivity is already launching. Ignoring repeated click.");
            return;
        }

        // Set flag and temporarily disable clickability
        isLaunchingOrderStatus = true;
        recyclerView.setEnabled(false);

        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("orderCustomerName", order.getCustomerName());
        intent.putExtra("orderCustomerID", order.getCustomerID());
        intent.putExtra("orderType", order.getOrderType());
        intent.putExtra("orderTime", order.getOrderTime());
        intent.putExtra("staffID", order.getStaffID());
        intent.putExtra("orderStatus", order.getOrderStatus());

        startActivityForResult(intent, REQUEST_CODE_ORDER_STATUS);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + ", resultCode=" + resultCode);

        // Reset control flags
        isLaunchingOrderStatus = false;
        recyclerView.setEnabled(true);

        if (requestCode == REQUEST_CODE_ORDER_STATUS) {
            if (resultCode == RESULT_OK) {
                Log.d(TAG, "Order status updated. Refreshing list...");
                if (!staffId.equals("Unknown")) {
                    fetchOrdersForStaff(staffId);
                }
                Toast.makeText(this, "Order status updated successfully", Toast.LENGTH_SHORT).show();
            } else if (resultCode == RESULT_CANCELED) {
                Log.d(TAG, "Order status update canceled.");
                Toast.makeText(this, "Order status update canceled", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
