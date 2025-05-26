package com.example.dijotracker;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import  androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnOrderClickListener listener;
    private Context context;  // Added context

    // ✅ Interface for handling clicks
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    // ✅ Constructor ensuring dependencies are properly passed and context added
    public OrderAdapter(Context context, List<Order> orderList, OnOrderClickListener listener) {
        this.context = context;  // Set context
        this.orderList = orderList != null ? orderList : List.of(); // Prevent null list errors
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order currentOrder = orderList.get(position);

        holder.customerNameTextView.setText(currentOrder.getCustomerName());

        // ✅ Improved details format & null safety
        String details = String.format("Staff ID: %s | Type: %s | Status: %s",
                currentOrder.getStaffID() != null ? currentOrder.getStaffID() : "N/A",
                currentOrder.getOrderType() != null ? currentOrder.getOrderType() : "Unknown",
                currentOrder.getOrderStatus() != null ? currentOrder.getOrderStatus() : "Pending");

        holder.orderDetailsTextView.setText(details);
        holder.orderTimeTextView.setText(currentOrder.getOrderTime() != null ? currentOrder.getOrderTime() : "Time Unavailable");

        // ✅ Safe click listener setup - now launches OrderStatusActivity
        holder.itemView.setOnClickListener(v -> {
            if (listener != null && currentOrder != null) {
                // Launch OrderStatusActivity with intent extras
                Intent intent = new Intent(context, OrderStatusActivity.class);
                intent.putExtra("orderCustomerID", currentOrder.getCustomerID());
                intent.putExtra("orderType", currentOrder.getOrderType());
                intent.putExtra("orderTime", currentOrder.getOrderTime());
                context.startActivity(intent);

                // Also call the listener if needed
                listener.onOrderClick(currentOrder);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView customerNameTextView, orderDetailsTextView, orderTimeTextView;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            customerNameTextView = itemView.findViewById(R.id.tvCustomerName);
            orderDetailsTextView = itemView.findViewById(R.id.tvOrderDetails);
            orderTimeTextView = itemView.findViewById(R.id.tvOrderTime);
        }
    }
}
