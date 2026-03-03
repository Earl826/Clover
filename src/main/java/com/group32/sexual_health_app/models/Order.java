package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

public class Order {

    @SerializedName("order_id")
    private Integer id;
    @SerializedName("ordered_by")
    private User orderedBy;
    private TestingKit kit;
    private String result;
    private String status;



    public Order(Integer id, User orderedBy, TestingKit kit, String result, String status) {
        this.id = id;
        this.orderedBy = orderedBy;
        this.kit = kit;
        this.result = result;
        this.status = status;
    }

    public Order(User orderedBy, TestingKit kit) {
        this.orderedBy = orderedBy;
        this.kit = kit;
        this.status = "Ordered";
    }

    public Integer getID(){return id;}
    public User getOrderedBy(){return orderedBy;}
    public TestingKit getKit() { return kit; }
    public String getStatus() { return status; }

}

