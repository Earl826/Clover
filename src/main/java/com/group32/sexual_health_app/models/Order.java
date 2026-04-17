package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;
import com.group32.sexual_health_app.utils.OrderStatus;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Order {

    @SerializedName("order_id")
    private Integer id;
    @SerializedName("ordered_by")
    private User orderedBy;
    private TestingKit kit;
    private String result;
    private OrderStatus status;
    private String address;



    public Order(Integer id, User orderedBy, TestingKit kit, String result, String status, String address) {
        this.id = id;
        this.orderedBy = orderedBy;
        this.kit = kit;
        this.result = result;
        try{
            this.status = OrderStatus.valueOf(status);
        }
        catch(IllegalArgumentException e){
            throw new IllegalArgumentException("Invalid order status");
        }
        this.address = address;
    }

    public Order(User orderedBy, TestingKit kit) {
        this.orderedBy = orderedBy;
        this.kit = kit;
        this.status = OrderStatus.Ordered;
        this.address = orderedBy.getAddress();
    }

    public Integer getID(){return id;}
    public User getOrderedBy(){return orderedBy;}
    public TestingKit getKit() { return kit; }
    public OrderStatus getStatus() { return status; }
    public String getResult() { return result; }

    public String getAddress() { return address; }
}

