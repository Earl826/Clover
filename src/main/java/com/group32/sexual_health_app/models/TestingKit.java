package com.group32.sexual_health_app.models;

public class TestingKit {

    private Integer id;
    private String testType;
    private String status;
    private String result;

    public TestingKit(Integer id, String testType, String status) {
        this.id = id;
        this.testType = testType;
        this.status = status;
    }

    public TestingKit(Integer id, String testType, String status, String result) {
        this.id = id;
        this.testType = testType;
        this.status = status;
        this.result = result;
    }

    public void updateStatus(String newStatus) {status = newStatus;}
    public void setResult(String result) {this.result = result;}
    public Integer getID() {return id;}
}
