package com.example.dijotracker;

public class Order {
    private String customerName;
    private String customerID;
    private String orderType;
    private String orderTime;
    private String orderStatus;  // new field added
    private String staffID;

    // Constructor
    public Order(String customerName, String customerID, String orderType, String orderTime, String orderStatus, String staffID) {
        this.customerName = customerName;
        this.customerID = customerID;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.orderStatus = orderStatus;
        this.staffID = staffID;
    }

    // Getters
    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerID() {
        return customerID;
    }

    public String getOrderType() {
        return orderType;
    }

    public String getOrderTime() {
        return orderTime;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getStaffID() {
        return staffID;
    }

    // Setters if needed
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}
