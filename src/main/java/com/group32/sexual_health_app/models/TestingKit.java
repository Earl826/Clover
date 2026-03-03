package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

public class TestingKit {

    @SerializedName("kit_id")
    private Integer id;

    @SerializedName("name")
    private String testType;

    private String description;

    public TestingKit(Integer id, String testType, String description) {
        this.id = id;
        this.testType = testType;
        this.description = description;
    }

    public TestingKit(String testType,  String description) {
        this.testType = testType;
        this.description = description;
    }

    public Integer getID() {return id;}

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return testType;
    }
}
