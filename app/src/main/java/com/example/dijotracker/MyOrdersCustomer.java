package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyOrdersCustomer extends AppCompatActivity {

    private RecyclerView rvCusOrders;
    private CustomerOrdersAdapter adapter;
    private List<CustomerOrder> orderList;
    private static final String URL = "https://lamp.ms.wits.ac.za/home/s2840850/get_customer_orders.php";
    private static final String TAG = "MyOrdersCustomer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history_customer);

        rvCusOrders = findViewById(R.id.rvCusOrders);
        rvCusOrders.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        adapter = new CustomerOrdersAdapter(this, orderList);
        rvCusOrders.setAdapter(adapter);

        // Get customer ID from intent
        String cusId = getIntent().getStringExtra("Cus_Id");

        if (cusId != null && !cusId.isEmpty()) {
            Log.d(TAG, "Fetching orders for cusId: " + cusId);
            fetchOrders(cusId);
        } else {
            Toast.makeText(this, "No customer ID provided", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "cusId is null or empty");
        }

        Button btnBackCus = findViewById(R.id.btnBackCus);
        btnBackCus.setOnClickListener(view -> {
            Intent i = new Intent(MyOrdersCustomer.this, FirstCustomerPage.class);
            startActivity(i);
            finish();
        });
    }

    private void fetchOrders(String cusId) {
        StringRequest request = new StringRequest(Request.Method.POST, URL,
                response -> {
                    try {
                        Log.d(TAG, "Response received: " + response);
                        JSONArray jsonArray = new JSONArray(response);
                        orderList.clear();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            CustomerOrder order = new CustomerOrder(
                                    obj.optString("Ord_id", ""),
                                    obj.optString("Cus_id", ""),
                                    obj.optString("Res_name", ""),
                                    obj.optString("Order_type", ""),
                                    obj.optString("Ord_Time", ""),
                                    obj.optString("Ord_Status", ""),
                                    obj.optString("Res_id", ""),
                                    obj.optString("Staff_id", ""),
                                    obj.optInt("rating", 0)
                            );
                            orderList.add(order);
                        }

                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error: ", e);
                        Toast.makeText(MyOrdersCustomer.this, "Error parsing orders", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley error: ", error);
                    Toast.makeText(MyOrdersCustomer.this, "Failed to fetch orders: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("cusId", cusId);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
