package com.group32.sexual_health_app.models;

import java.util.ArrayList;
import java.util.List;

public class Article {
    private String title;
    private String body;
    private List<Tag> tags;

    public Article(String title, String body) {
        this.title = title;
        this.body = body;
        this.tags = new ArrayList<>();
    }

    public String getTitle() {return title;}
    public String getBody() {return body;}
    public List<Tag> getTags() {return tags;}

    public void addTag(Tag tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }
}
