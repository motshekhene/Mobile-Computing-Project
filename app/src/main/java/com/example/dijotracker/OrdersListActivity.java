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

public class OrdersListActivity extends AppCompatActivity implements OrderAdapter.OnOrderClickListener { // ✅ Implement listener

    private List<Order> ordersList = new ArrayList<>();
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private String staffId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_list);

        // Retrieve Staff ID from Intent
        staffId = getIntent().getStringExtra("Staff_Id");
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown"; // Prevent errors
            Toast.makeText(this, "Staff ID not received! Please try again.", Toast.LENGTH_SHORT).show();
        }

        // ✅ Debugging statement to check Staff ID
        Log.d("OrdersListActivity", "Retrieved Staff ID: " + staffId);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.rvOrdersCus);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Correctly pass `this` as the listener
        adapter = new OrderAdapter(ordersList, this);
        recyclerView.setAdapter(adapter);

        // Fetch orders if Staff ID is valid
        if (!staffId.equals("Unknown")) {
            fetchOrdersForStaff(staffId);
        }

        // Back button functionality
        Button btnOrderBack = findViewById(R.id.btnOrderBack);
        btnOrderBack.setOnClickListener(view -> {
            Intent i = new Intent(OrdersListActivity.this, AddOrdersStaff.class);
            startActivity(i);
        });
    }

    private void fetchOrdersForStaff(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/view_orders_by_staff.php?staff_id=" + staffId;
        Log.d("OrdersListActivity", "Fetching orders from: " + url); // ✅ Debug API request

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    ordersList.clear();
                    Log.d("OrdersListActivity", "API Response Received: " + response.toString()); // ✅ Debug API response
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject orderJson = response.getJSONObject(i);
                            Order order = new Order(
                                    orderJson.getString("customerID"),
                                    orderJson.getString("customerName"),
                                    orderJson.getString("orderType"),
                                    orderJson.getString("orderTime"),
                                    staffId // ✅ Ensuring correct Staff ID handling
                            );
                            ordersList.add(order);
                        } catch (JSONException e) {
                            Log.e("JSONError", "Error parsing order JSON: " + e.getMessage());
                        }
                    }
                    adapter.notifyDataSetChanged(); // ✅ Ensure UI updates
                    Log.d("OrdersListActivity", "Total Orders Loaded: " + ordersList.size());
                },
                error -> Log.e("APIError", "Error fetching orders: " + error.getMessage()));

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(jsonArrayRequest);
    }

    // ✅ Correctly override OnOrderClickListener method
    @Override
    public void onOrderClick(Order order) {
        Log.d("OrdersListActivity", "Clicked Order: " + order.getCustomerName()); // ✅ Debug order click
        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("orderCustomerName", order.getCustomerName());
        intent.putExtra("orderCustomerID", order.getCustomerID());
        intent.putExtra("orderType", order.getOrderType());
        intent.putExtra("orderTime", order.getOrderTime());
        intent.putExtra("staffID", order.getStaffID());
        startActivity(intent);
    }
}