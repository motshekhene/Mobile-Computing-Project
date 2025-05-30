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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerOrdersAdapter extends RecyclerView.Adapter<CustomerOrdersAdapter.OrderViewHolder> {

    private final Context context;
    private final List<CustomerOrder> orderList;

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

        // Format display text
        String customerIdLabel = "CustomerID: ";
        String customerIdValue = order.getCustomerID() + "\n";
        String details = "Restaurant: " + order.getRestaurantName()
                + "\nType: " + order.getOrderType()
                + "\nTime: " + order.getOrderTime();

        SpannableString spannable = new SpannableString(customerIdLabel + customerIdValue + details);
        spannable.setSpan(
                new StyleSpan(android.graphics.Typeface.BOLD),
                0,
                customerIdLabel.length(),
                0);

        holder.tvOrderDetails.setText(spannable);
        holder.tvOrderStatus.setText("Status: " + order.getOrderStatus());

        Animation popAnim = AnimationUtils.loadAnimation(context, R.anim.thumb_pop);
        holder.btnThumbsUp.setOnClickListener(v -> {
            v.startAnimation(popAnim);
            Toast.makeText(context, "Liked order from " + order.getRestaurantName(), Toast.LENGTH_SHORT).show();
            order.setRating(1);
            updateRestaurantRating(order.getRestaurantID(), 1);  // Thumbs up = +1
            updateOrderRating(order.getOrderID(), 1);            // Update order rating too
            holder.btnThumbsUp.setVisibility(View.GONE);
            holder.btnThumbsDown.setVisibility(View.GONE);
        });

        holder.btnThumbsDown.setOnClickListener(v -> {
            v.startAnimation(popAnim);
            Toast.makeText(context, "Disliked order from " + order.getRestaurantName(), Toast.LENGTH_SHORT).show();
            order.setRating(-1);
            updateRestaurantRating(order.getRestaurantID(), -1); // Thumbs down = -1
            updateOrderRating(order.getOrderID(), -1);           // Update order rating too
            holder.btnThumbsUp.setVisibility(View.GONE);
            holder.btnThumbsDown.setVisibility(View.GONE);
        });



    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    // Inside CustomerOrdersAdapter.java
    private void updateRestaurantRating(String resId, int ratingChange) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/update_rating.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> Toast.makeText(context, "Restaurant rating updated!", Toast.LENGTH_SHORT).show(),
                error -> {
                    String errMsg = (error.networkResponse != null)
                            ? "HTTP status code: " + error.networkResponse.statusCode
                            : "Error: " + error.getMessage();
                    Toast.makeText(context, "Failed: " + errMsg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("resId", resId);
                params.put("ratingChange", String.valueOf(ratingChange));
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(stringRequest);
    }

    private void updateOrderRating(String orderId, int ratingValue) {
        String url = "https://lamp.ms.wits.ac.za/home/s2840850/update_order_rating.php";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> Toast.makeText(context, "Order rating updated!", Toast.LENGTH_SHORT).show(),
                error -> {
                    String errMsg = (error.networkResponse != null)
                            ? "HTTP status code: " + error.networkResponse.statusCode
                            : "Error: " + error.getMessage();
                    Toast.makeText(context, "Order rating failed: " + errMsg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("orderId", orderId);
                params.put("rating", String.valueOf(ratingValue));
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(stringRequest);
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
