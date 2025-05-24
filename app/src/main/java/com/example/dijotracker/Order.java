package com.example.dijotracker;

public class Order {
    private String customerName;
    private String customerID;
    private String orderType;
    String StaffID;
    private String orderTime;
    private String status;  // NEW: status field

    public Order(String customerName, String customerID, String orderType,String orderTime, String StaffID) {
        this.customerName = customerName;
        this.StaffID=StaffID;
        this.customerID = customerID;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.status = "Pending"; // Default status when order is created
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

    public  String getStaffID(){
        return StaffID;
    }

    public String getOrderTime() {
        return orderTime;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setStaffID(String StaffID){
        this.StaffID=StaffID;
    }
    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }


    public void setOrderTime(String orderTime) {
        this.orderTime = orderTime;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
