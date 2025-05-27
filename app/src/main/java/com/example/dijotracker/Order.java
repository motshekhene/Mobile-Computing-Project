package com.example.dijotracker;

public class Order {
    private int orderId;               // Added for identifying the order
    private String customerName;
    private String customerID;
    private String orderType;
    private String orderTime;
    private String orderStatus;
    private String staffID;

    // Updated constructor with orderId
    public Order(int orderId, String customerName, String customerID, String orderType, String orderTime, String orderStatus, String staffID) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerID = customerID;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.orderStatus = orderStatus;
        this.staffID = staffID;
    }

    // Getters
    public int getOrderId() {
        return orderId;
    }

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

    // Setter
    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}
