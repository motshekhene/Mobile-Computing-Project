package com.example.dijotracker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;



public class Order {
    private String orderId;
    private String customerName;
    private String status;

    // Constructor with default status Pending
    public Order(String orderId, String customerName) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.status = OrderStatus.PENDING;
    }

    // Getters and setters
    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getStatus() {
        return status;
    }

    /**
     * Sets status if valid; returns true if set successfully.
     */
    public boolean setStatus(String status) {
        if (OrderStatus.isValidStatus(status)) {
            this.status = status;
            return true;
        }
        return false;
    }
}
