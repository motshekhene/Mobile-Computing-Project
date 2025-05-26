package com.example.dijotracker;

import android.content.Context;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CustomerOrdersAdapter extends RecyclerView.Adapter<CustomerOrdersAdapter.OrderViewHolder> {

    private final Context context;
    private final List<CustomerOrder> orderList;

    // Constructor
    public CustomerOrdersAdapter(Context context, List<CustomerOrder> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.cust_order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        CustomerOrder order = orderList.get(position);

        // Compose the string parts
        String customerIdLabel = "CustomerID: ";
        String customerIdValue = order.getCustomerID() + "\n";  // Make sure getCustomerID() exists
        String details = "Restaurant: " + order.getRestaurantName()
                + "\nType: " + order.getOrderType()
                + "\nTime: " + order.getOrderTime();

        // Create SpannableString to bold "CustomerID: "
        SpannableString spannable = new SpannableString(customerIdLabel + customerIdValue + details);

        // Bold only "CustomerID: " part
        spannable.setSpan(
                new StyleSpan(android.graphics.Typeface.BOLD),
                0,
                customerIdLabel.length(),
                0);

        holder.tvOrderDetails.setText(spannable);
        holder.tvOrderStatus.setText("Status: " + order.getOrderStatus());

        // Load animation
        Animation popAnim = AnimationUtils.loadAnimation(context, R.anim.thumb_pop);

        holder.btnThumbsUp.setOnClickListener(v -> {
            v.startAnimation(popAnim);
            Toast.makeText(context, "Liked order from " + order.getRestaurantName(), Toast.LENGTH_SHORT).show();
            order.setRating(1);  // thumbs up = 1
            // TODO: Save this rating to DB/backend
        });

        holder.btnThumbsDown.setOnClickListener(v -> {
            v.startAnimation(popAnim);
            Toast.makeText(context, "Disliked order from " + order.getRestaurantName(), Toast.LENGTH_SHORT).show();
            order.setRating(-1);  // thumbs down = -1
            // TODO: Save this rating to DB/backend
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderDetails, tvOrderStatus;
        ImageButton btnThumbsUp, btnThumbsDown;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderDetails = itemView.findViewById(R.id.tvOrderDetails);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            btnThumbsUp = itemView.findViewById(R.id.btnThumbsUp);
            btnThumbsDown = itemView.findViewById(R.id.btnThumbsDown);
        }
    }
}
