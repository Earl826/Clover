package com.group32.sexual_health_app.models;

import java.util.UUID;

public class Order {

    private Integer id;
    private UUID orderedBy;
    private TestingKit kit;
    private String result;
    private String status;



    public Order(Integer id, UUID orderedBy, TestingKit kit, String result, String status) {
        this.id = id;
        this.orderedBy = orderedBy;
        this.kit = kit;
        this.result = result;
        this.status = status;
    }

    public Order(UUID orderedBy, TestingKit kit) {
        this.orderedBy = orderedBy;
        this.kit = kit;
        this.status = "ordered";
    }

    public Integer getID(){return id;}

}

