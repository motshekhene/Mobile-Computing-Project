package com.example.dijotracker;

public class CustomerOrder {
    private String orderID;       // auto-incremented ID from DB
    private String customerID;
    private String restaurantName;
    private String orderType;
    private String orderTime;
    private String orderStatus;
    private String restaurantID;
    private String staffID;
    private int rating;

    public CustomerOrder(String orderID, String customerID, String restaurantName, String orderType,
                         String orderTime, String orderStatus, String restaurantID,
                         String staffID, int rating) {
        this.orderID = orderID;
        this.customerID = customerID;
        this.restaurantName = restaurantName;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.orderStatus = orderStatus;
        this.restaurantID = restaurantID;
        this.staffID = staffID;
        this.rating = rating;
    }

    // Getters
    public String getOrderID() { return orderID; }
    public String getCustomerID() { return customerID; }
    public String getRestaurantName() { return restaurantName; }
    public String getOrderType() { return orderType; }
    public String getOrderTime() { return orderTime; }
    public String getOrderStatus() { return orderStatus; }
    public String getRestaurantID() { return restaurantID; }
    public String getStaffID() { return staffID; }
    public int getRating() { return rating; }

    // Setter for rating to update in UI
    public void setRating(int rating) { this.rating = rating; }
}
