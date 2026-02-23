package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

public class TestKit {

    @SerializedName("kit_id")
    Integer id;
    String name;
    String description;

    public TestKit(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public TestKit(String name, String description) {
        this.name = name;
        this.description = description;
    }


    public String getName(){
        return name;
    }
}
