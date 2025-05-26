package com.example.dijotracker;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnOrderClickListener listener;
    private Context context;

    // Interface for click handling
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(Context context, List<Order> orderList, OnOrderClickListener listener) {
        this.context = context;
        this.orderList = orderList != null ? orderList : List.of();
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

        String details = String.format("Staff ID: %s | Type: %s | Status: %s",
                currentOrder.getStaffID() != null ? currentOrder.getStaffID() : "N/A",
                currentOrder.getOrderType() != null ? currentOrder.getOrderType() : "Unknown",
                currentOrder.getOrderStatus() != null ? currentOrder.getOrderStatus() : "Pending");

        holder.orderDetailsTextView.setText(details);
        holder.orderTimeTextView.setText(currentOrder.getOrderTime() != null ? currentOrder.getOrderTime() : "Time Unavailable");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null && currentOrder != null) {
                Intent intent = new Intent(context, OrderStatusActivity.class);
                intent.putExtra("orderCustomerName", currentOrder.getCustomerName());
                intent.putExtra("orderCustomerID", currentOrder.getCustomerID());
                intent.putExtra("orderType", currentOrder.getOrderType());
                intent.putExtra("orderTime", currentOrder.getOrderTime());
                intent.putExtra("orderStatus", currentOrder.getOrderStatus());
                intent.putExtra("staffID", currentOrder.getStaffID());
                context.startActivity(intent);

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
