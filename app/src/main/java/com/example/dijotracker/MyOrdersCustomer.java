package com.example.dijotracker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersCustomer extends AppCompatActivity {

    private RecyclerView rvCusOrders;
    private CustomerOrdersAdapter adapter;
    private List<CustomerOrder> orderList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history_customer);
        rvCusOrders = findViewById(R.id.rvCusOrders);
        rvCusOrders.setLayoutManager(new LinearLayoutManager(this));

        // Sample test data
        orderList = new ArrayList<>();
        orderList.add(new CustomerOrder(
                "001",
                "Lebo",
                "Spur",
                "Burger & Chips",
                "2025-05-26 12:30",
                "Ready",
                "STF001",
                4
        ));
        orderList.add(new CustomerOrder(
                "002",
                "Lebo",
                "KFC",
                "Zinger Box Meal",
                "2025-05-26 13:10",
                "Collected",
                "STF002",
                3
        ));

        adapter = new CustomerOrdersAdapter(this, orderList);
        rvCusOrders.setAdapter(adapter);
    }
}
