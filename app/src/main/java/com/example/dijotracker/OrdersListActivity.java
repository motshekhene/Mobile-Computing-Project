package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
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

    private List<Order> ordersList = new ArrayList<>();
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private String staffId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_list);

        // Retrieve Staff ID from Intent extras
        staffId = getIntent().getStringExtra("Staff_Id");
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown"; // Prevent null pointer errors later
            Toast.makeText(this, "Staff ID not received! Please try again.", Toast.LENGTH_SHORT).show();
        }

        Log.d("OrdersListActivity", "Retrieved Staff ID: " + staffId);

        // Setup RecyclerView and Adapter
        recyclerView = findViewById(R.id.rvOrdersCus);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(this, ordersList, this);
        recyclerView.setAdapter(adapter);
        recyclerView.setVisibility(View.VISIBLE);

        // Only fetch orders if Staff ID is valid
        if (!staffId.equals("Unknown")) {
            fetchOrdersForStaff(staffId);
        }

        // Back button to go to previous screen
        Button btnOrderBack = findViewById(R.id.btnOrderBack);
        btnOrderBack.setOnClickListener(view -> {
            Intent i = new Intent(OrdersListActivity.this, AddOrdersStaff.class);
            startActivity(i);
            finish(); // Close this activity so back stack is clean
        });
    }

    private void fetchOrdersForStaff(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/view_orders_by_staff.php?staff_id=" + staffId;
        Log.d("OrdersListActivity", "Fetching orders from URL: " + url);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    ordersList.clear();
                    Log.d("OrdersListActivity", "API Response Received: " + response.toString());

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject orderJson = response.getJSONObject(i);
                            Log.d("OrdersListActivity", "Order JSON object: " + orderJson.toString());

                            // Defensive parsing with default fallback
                            String customerID = orderJson.optString("Cus_id", "N/A");
                            String orderType = orderJson.optString("Order_type", "Unknown");
                            String orderTime = orderJson.optString("Ord_Time", "Unknown");
                            String staffIDFromJson = orderJson.optString("Staff_id", "Unknown");

                            Order order = new Order(
                                    "",             // Customer name not provided by API
                                    customerID,
                                    orderType,
                                    orderTime,
                                    staffIDFromJson
                            );
                            ordersList.add(order);
                        } catch (JSONException e) {
                            Log.e("OrdersListActivity", "JSON parsing error: " + e.getMessage());
                        }
                    }

                    Log.d("OrdersListActivity", "Total Orders Loaded: " + ordersList.size());

                    if (!ordersList.isEmpty()) {
                        adapter.notifyDataSetChanged();
                        recyclerView.invalidate();
                    } else {
                        Toast.makeText(this, "No orders found for this staff ID.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("OrdersListActivity", "Error fetching orders: " + error.getMessage());
                    Toast.makeText(this, "Failed to fetch orders. Please try again.", Toast.LENGTH_SHORT).show();
                });

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonArrayRequest);
    }

    @Override
    public void onOrderClick(Order order) {
        // DEBUG: Log all order details before sending to next activity
        Log.d("OrdersListActivity", "Clicked Order Details:");
        Log.d("OrdersListActivity", "CustomerID: " + order.getCustomerID());
        Log.d("OrdersListActivity", "CustomerName: " + order.getCustomerName());
        Log.d("OrdersListActivity", "OrderType: " + order.getOrderType());
        Log.d("OrdersListActivity", "OrderTime: " + order.getOrderTime());
        Log.d("OrdersListActivity", "StaffID: " + order.getStaffID());

        // Prepare Intent with order data to send to OrderStatusActivity
        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("orderCustomerName", order.getCustomerName()); // may be empty if not in API
        intent.putExtra("orderCustomerID", order.getCustomerID());
        intent.putExtra("orderType", order.getOrderType());
        intent.putExtra("orderTime", order.getOrderTime());
        intent.putExtra("staffID", order.getStaffID());
        startActivity(intent);
    }
}
