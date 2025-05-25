//package com.example.dijotracker;
//import com.example.dijotracker.customer_profile;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.widget.Button;
//
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.util.List;
//
//public class MyOrdersCustomer extends AppCompatActivity implements OrderAdapter.OnOrderClickListener {
//
//    private List<Order> ordersListCus;
//    private RecyclerView recyclerViewCus;
//    private OrderAdapter adapterCus;
//
//    @Override
//    protected void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_order_history_customer);
//
//        // Use your static OrderStorage directly
//        ordersListCus = OrderStorage.getOrders();
//
//        recyclerViewCus = findViewById(R.id.rvCusOrders);
//        recyclerViewCus.setLayoutManager(new LinearLayoutManager(this));
//
//        adapterCus = new OrderAdapter(ordersListCus, this);
//        recyclerViewCus.setAdapter(adapterCus);
//
//        Button btnOrderBack = findViewById(R.id.btnBackCus);
//        btnOrderBack.setOnClickListener(view -> {
//            Intent i = new Intent(MyOrdersCustomer.this, FirstCustomerPage.class);
//            startActivity(i);
//        });
//    }
//
//    @Override
//    public void onOrderClick(Order order) {
//        Intent intent = new Intent(this, MyOrdersCustomer.class);
//        intent.putExtra("orderCustomerName", order.getCustomerName());
//        intent.putExtra("orderCustomerID", order.getCustomerID());
//        intent.putExtra("orderType", order.getOrderType());
//        intent.putExtra("orderTime", order.getOrderTime());
//        // Pass status later if added
//
//        startActivity(intent);
//    }
//}
