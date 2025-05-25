package com.example.dijotracker;

public class Order {
    private String customerName;
    private String customerID;
    private String orderType;
    private String staffID;  // ✅ Ensure private field exists
    private String orderTime;
    private String status;

    // ✅ Constructor without status (auto-sets "Pending")
    public Order(String customerName, String customerID, String orderType, String orderTime, String staffID) {
        this.customerName = customerName;
        this.customerID = customerID;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.staffID = staffID;  // ✅ Correctly set here
        this.status = "Pending";
    }

    // ✅ Constructor with custom status
    public Order(String customerName, String customerID, String orderType, String orderTime, String staffID, String status) {
        this.customerName = customerName;
        this.customerID = customerID;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.staffID = staffID;
        this.status = (status == null || status.isEmpty()) ? "Pending" : status;
    }

    // Getters
    public String getCustomerName() { return customerName; }
    public String getCustomerID() { return customerID; }
    public String getOrderType() { return orderType; }
    public String getStaffID() { return staffID; }  // ✅ Ensure getter exists
    public String getOrderTime() { return orderTime; }
    public String getStatus() { return status; }

    // Setters
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setCustomerID(String customerID) { this.customerID = customerID; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public void setOrderTime(String orderTime) { this.orderTime = orderTime; }
    public void setStaffID(String staffID) { this.staffID = staffID; }  // ✅ Ensure setter exists
    public void setStatus(String status) { this.status = (status == null || status.isEmpty()) ? "Pending" : status; }

    // Debugging helper method
    @Override
    public String toString() {
        return String.format(
                "Order{customerName='%s', customerID='%s', orderType='%s', staffID='%s', orderTime='%s', status='%s'}",
                customerName, customerID, orderType, staffID, orderTime, status
        );
    }
}