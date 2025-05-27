package com.example.dijotracker;

public class CustomerOrder {
    private String id;
    private String customerID;
    private String restaurantID;
    private String restaurantName;
    private String orderType;
    private String orderTime;
    private String orderStatus;
    private String staffID;
    private int rating;


    public CustomerOrder(String id, String customerID, String restaurantID, String restaurantName,
                         String orderType, String orderTime, String orderStatus,
                         String staffID, int rating) {
        this.id = id;
        this.customerID = customerID;
        this.restaurantID = restaurantID;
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

    public String getRestaurantID() {
        return restaurantID;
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

    public int getRating() {
        return rating;
    }

    // Setters
    public void setRating(int rating) {
        this.rating = rating;
    }
}
