package com.example.dijotracker;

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

    // Interface for click callbacks
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    // Constructor with listener parameter
    public OrderAdapter(List<Order> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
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

        String details = "Staff: " + currentOrder.getStaffName() + " | Type: " + currentOrder.getOrderType();
        holder.orderDetailsTextView.setText(details);

        holder.orderTimeTextView.setText(currentOrder.getOrderTime());

        // Set click listener on item view
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(currentOrder);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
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
