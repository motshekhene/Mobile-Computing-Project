package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrdersListActivity extends AppCompatActivity implements OrderAdapter.OnOrderClickListener {

    private List<Order> ordersList;
    private RecyclerView recyclerView;
    private OrderAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_list);

        // Use your static OrderStorage directly
        ordersList = OrderStorage.getOrders();

        recyclerView = findViewById(R.id.rvOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OrderAdapter(ordersList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onOrderClick(Order order) {
        Intent intent = new Intent(this, OrderStatusActivity.class);
        intent.putExtra("orderCustomerName", order.getCustomerName());
        intent.putExtra("orderCustomerID", order.getCustomerID());
        intent.putExtra("orderType", order.getOrderType());
        intent.putExtra("orderStaffName", order.getStaffName());
        intent.putExtra("orderTime", order.getOrderTime());
        // Pass status later if added

        startActivity(intent);
    }
}
