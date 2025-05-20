package com.example.dijotracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OrderStatusAdapter extends RecyclerView.Adapter<OrderStatusAdapter.StatusViewHolder> {

    private Context context;
    private List<Order> orderList;

    public OrderStatusAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public StatusViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.order_status_item, parent, false);
        return new StatusViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatusViewHolder holder, int position) {
        Order order = orderList.get(position);

        holder.tvOrderInfo.setText("Order by: " + order.getCustomerName());

        // Pre-select current status if known
        switch (order.getStatus()) {
            case "Pending":
                holder.rbPending.setChecked(true);
                break;
            case "Ready":
                holder.rbReady.setChecked(true);
                break;
            case "Collected":
                holder.rbCollected.setChecked(true);
                break;
        }

        holder.btnUpdateStatus.setOnClickListener(v -> {
            int checkedId = holder.statusRadioGroup.getCheckedRadioButtonId();
            String newStatus = "Pending"; // default

            if (checkedId == holder.rbReady.getId()) newStatus = "Ready";
            else if (checkedId == holder.rbCollected.getId()) newStatus = "Collected";

            order.setStatus(newStatus);
            Toast.makeText(context, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class StatusViewHolder extends RecyclerView.ViewHolder {

        TextView tvOrderInfo;
        RadioGroup statusRadioGroup;
        RadioButton rbPending, rbReady, rbCollected;
        Button btnUpdateStatus;

        public StatusViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderInfo = itemView.findViewById(R.id.tvOrderInfo);
            statusRadioGroup = itemView.findViewById(R.id.statusRadioGroup);
            rbPending = itemView.findViewById(R.id.rbPending);
            rbReady = itemView.findViewById(R.id.rbReady);
            rbCollected = itemView.findViewById(R.id.rbCollected);
            btnUpdateStatus = itemView.findViewById(R.id.btnUpdateStatus);
        }
    }
}
