package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

import java.util.Objects;

public class Tag {

    @SerializedName("tag_name")
    private String name;

    public Tag(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tag tag = (Tag) o;
        return Objects.equals(name, tag.name);
    }
}
