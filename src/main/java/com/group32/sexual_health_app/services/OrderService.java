package com.group32.sexual_health_app.services;

public class OrderService extends BaseService {

    private static OrderService instance;

    private OrderService() {
    }

    public static OrderService getInstance() {
        if (instance == null) {
            instance = new OrderService();
        }
        return instance;
    }





}
