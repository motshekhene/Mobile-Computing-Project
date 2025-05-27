package com.example.dijotracker;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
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
    private TextView tvAverageRating;
    private boolean isLaunchingOrderStatus = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_list);

        if (savedInstanceState != null) {
            isLaunchingOrderStatus = savedInstanceState.getBoolean("isLaunchingOrderStatus", false);
        }

        staffId = getIntent().getStringExtra("Staff_Id");
        if (staffId == null || staffId.isEmpty()) {
            staffId = "Unknown";
            Toast.makeText(this, "Staff ID not received! Please try again.", Toast.LENGTH_SHORT).show();
        }

        recyclerView = findViewById(R.id.rvOrdersCus);
        progressBar = findViewById(R.id.progressBar);
        tvAverageRating = findViewById(R.id.tvAverageRating);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(this, ordersList, this);
        recyclerView.setAdapter(adapter);
        recyclerView.setVisibility(View.VISIBLE);

        DividerItemDecoration divider = new DividerItemDecoration(this, DividerItemDecoration.VERTICAL);
        Drawable dividerDrawable = ContextCompat.getDrawable(this, R.drawable.recycler_divider);
        if (dividerDrawable != null) {
            divider.setDrawable(dividerDrawable);
            recyclerView.addItemDecoration(divider);
        }

        if (!staffId.equals("Unknown")) {
            fetchOrdersForStaff(staffId);
            fetchAverageRating(staffId);
        }

        Button btnOrderBack = findViewById(R.id.btnOrderBack);
        btnOrderBack.setOnClickListener(view -> finish());
    }

    private void fetchOrdersForStaff(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/view_orders_by_staff.php?staff_id=" + staffId;

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    ordersList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject orderJson = response.getJSONObject(i);

                            int orderId = orderJson.optInt("Ord_id", 0);  // ✅ added
                            String customerID = orderJson.optString("Cus_id", "N/A");
                            String orderType = orderJson.optString("Order_type", "Unknown");
                            String orderTime = orderJson.optString("Ord_Time", "Unknown");
                            String staffIDFromJson = orderJson.optString("Staff_id", "Unknown");
                            String orderStatusRaw = orderJson.optString("Ord_Status");
                            String orderStatus = (orderStatusRaw == null || orderStatusRaw.isEmpty()) ? "Pending" : orderStatusRaw;

                            // ✅ Use new constructor with orderId
                            Order order = new Order(
                                    orderId,
                                    customerID,
                                    customerID,
                                    orderType,
                                    orderTime,
                                    orderStatus,
                                    staffIDFromJson
                            );
                            ordersList.add(order);
                        } catch (JSONException e) {
                            Log.e(TAG, "JSON parsing error: " + e.getMessage());
                        }
                    }

                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    if (!ordersList.isEmpty()) {
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "No orders found for this staff ID.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Failed to fetch orders.", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void fetchAverageRating(String staffId) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/get_restaurant_rating_by_staff.php?staff_id=" + staffId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.has("average_rating")) {
                            double avgRating = response.getDouble("average_rating");
                            tvAverageRating.setText("Average Rating: " + avgRating);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Rating JSON error: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e(TAG, "Volley error fetching average rating: " + error.getMessage());
                    Toast.makeText(this, "Could not load rating.", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    public void onOrderClick(Order order) {
        if (isLaunchingOrderStatus) return;

        isLaunchingOrderStatus = true;
        recyclerView.setEnabled(false);

        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("orderId", order.getOrderId());  // ✅ include orderId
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
        isLaunchingOrderStatus = false;
        recyclerView.setEnabled(true);

        if (requestCode == REQUEST_CODE_ORDER_STATUS) {
            if (resultCode == RESULT_OK) {
                fetchOrdersForStaff(staffId);
                fetchAverageRating(staffId);
                Toast.makeText(this, "Order status updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Order update canceled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("isLaunchingOrderStatus", isLaunchingOrderStatus);
    }
}
