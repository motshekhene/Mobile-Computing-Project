package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyOrdersCustomer extends AppCompatActivity {

    private RecyclerView rvCusOrders;

    //Orders for customers
    private CustomerOrdersAdapter adapter;
    private List<CustomerOrder> orderList;
    private static final String URL = "https://lamp.ms.wits.ac.za/home/s2840850/get_customer_orders.php"; // Replace with your real PHP URL

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history_customer);

        // Get customer ID from intent
        String cusId = getIntent().getStringExtra("Cus_Id");

        rvCusOrders = findViewById(R.id.rvCusOrders);
        rvCusOrders.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        adapter = new CustomerOrdersAdapter(this, orderList);
        rvCusOrders.setAdapter(adapter);

        fetchOrders(cusId);  // Fetch orders from backend using customer ID

        Button btnBackCus = findViewById(R.id.btnBackCus);
        btnBackCus.setOnClickListener(view -> {
            Intent i = new Intent(MyOrdersCustomer.this, FirstCustomerPage.class);
            startActivity(i);
        });
    }

    private void fetchOrders(String cusId) {
        StringRequest request = new StringRequest(Request.Method.POST, URL,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        orderList.clear(); // clear any existing orders

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            CustomerOrder order = new CustomerOrder(
                                    obj.getString("Ord_id"),           // orderID first
                                    obj.getString("Cus_id"),           // customerID
                                    obj.getString("Res_name"),         // restaurantName
                                    obj.getString("Order_type"),       // orderType
                                    obj.getString("Ord_Time"),         // orderTime
                                    obj.getString("Ord_Status"),       // orderStatus
                                    obj.getString("Res_id"),           // restaurantID
                                    obj.getString("Staff_id"),         // staffID
                                    obj.getInt("rating")                // rating
                            );



                            orderList.add(order);
                        }

                        adapter.notifyDataSetChanged(); // refresh the RecyclerView
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MyOrdersCustomer.this, "Error parsing orders", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(MyOrdersCustomer.this, "Failed to fetch orders: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("cusId", cusId);  // Send customer ID to PHP
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
