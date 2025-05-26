package com.example.dijotracker;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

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

    private ActivityResultLauncher<Intent> orderStatusLauncher;

    private List<Order> ordersList = new ArrayList<>();
    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private String staffId;
    private String fromActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_list);

        // Get Staff ID
        staffId = getIntent().getStringExtra("Staff_Id");
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown";
            Toast.makeText(this, "Staff ID not received! Please try again.", Toast.LENGTH_SHORT).show();
        }

        fromActivity = getIntent().getStringExtra("fromActivity");
        Log.d("OrdersListActivity", "Retrieved Staff ID: " + staffId);
        Log.d("OrdersListActivity", "Came from: " + fromActivity);

        // Setup RecyclerView
        recyclerView = findViewById(R.id.rvOrdersCus);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(this, ordersList, this);
        recyclerView.setAdapter(adapter);
        recyclerView.setVisibility(View.VISIBLE);

        // Add divider
        DividerItemDecoration divider = new DividerItemDecoration(this, DividerItemDecoration.VERTICAL);
        Drawable dividerDrawable = ContextCompat.getDrawable(this, R.drawable.recycler_divider);
        if (dividerDrawable != null) {
            divider.setDrawable(dividerDrawable);
            recyclerView.addItemDecoration(divider);
        }

        // Load local orders initially (optional)
        ordersList.clear();
        ordersList.addAll(OrderStorage.getOrders());
        adapter.notifyDataSetChanged();

        // Setup ActivityResultLauncher for OrderStatusActivity
        orderStatusLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        // Refresh the orders list when returning from OrderStatusActivity
                        if (!staffId.equals("Unknown")) {
                            fetchOrdersForStaff(staffId);
                        }
                    }
                }
        );

        // Back button logic
        Button btnOrderBack = findViewById(R.id.btnOrderBack);
        btnOrderBack.setOnClickListener(view -> {
            Intent i;
            if ("FirstStaffPage".equals(fromActivity)) {
                i = new Intent(OrdersListActivity.this, FirstStaffPage.class);
            } else if ("AddOrdersStaff".equals(fromActivity)) {
                i = new Intent(OrdersListActivity.this, AddOrdersStaff.class);
            } else {
                i = new Intent(OrdersListActivity.this, FirstStaffPage.class);
            }
            startActivity(i);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!staffId.equals("Unknown")) {
            fetchOrdersForStaff(staffId);
        }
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

                            String customerID = orderJson.optString("Cus_id", "N/A");
                            String orderType = orderJson.optString("Order_type", "Unknown");
                            String orderTime = orderJson.optString("Ord_Time", "Unknown");
                            String staffIDFromJson = orderJson.optString("Staff_id", "Unknown");

                            String customerName = "Customer ID: " + customerID;

                            Order order = new Order(
                                    customerName,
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
        Log.d("OrdersListActivity", "Clicked Order: " + order.getCustomerID());

        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("orderCustomerName", order.getCustomerName());
        intent.putExtra("orderCustomerID", order.getCustomerID());
        intent.putExtra("orderType", order.getOrderType());
        intent.putExtra("orderTime", order.getOrderTime());
        intent.putExtra("orderStatus", ""); // Optional: send status if available
        intent.putExtra("staffID", order.getStaffID());

        // Use launcher to start activity for result
        orderStatusLauncher.launch(intent);
    }
}
