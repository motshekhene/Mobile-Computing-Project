package com.example.dijotracker;

public class CustomerOrder {
    private String id;
    private String customerID;
    private String restaurantName;  // ✅ New field
    private String orderType;
    private String orderTime;
    private String orderStatus;
    private String staffID;
    private int rating; // "liked", "disliked", or null

    // Constructor
    public CustomerOrder(String id, String customerID, String restaurantName, String orderType, String orderTime, String orderStatus, String staffID, int rating) {
        this.id = id;
        this.customerID= customerID;
        this.restaurantName = restaurantName;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.orderStatus = orderStatus;
        this.staffID = staffID;
        this.rating = rating;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getCustomerID() {
        return customerID;
    }

    public String getRestaurantName() {
        return restaurantName;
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

    public double getRating() {
        return rating;
    }

    // Setters
    public void setRating(int rating) {
        this.rating = rating;
    }
}
