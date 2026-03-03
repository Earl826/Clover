package com.group32.sexual_health_app.models;

public class Order {

    private Integer id;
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

}

