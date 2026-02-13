package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single knowledge base article.
 * Contains title, author and content (body, image path)
 * used to display in the ArticleView.
 */

public class Article {

    @SerializedName("article_id")
    private Integer id;
    private String title;
    private String author;
    private String body;

    @SerializedName("image_path")
    private String imagePath;

    @SerializedName("is_draft")
    private boolean isDraft;

    private List<Tag> tags;

    // constructor for existing articles. Has an id
    public Article(int id, String title, String author, String body, String imagePath, Boolean isDraft) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.body = body;
        this.imagePath = imagePath;
        this.tags = new ArrayList<>();
        this.isDraft = isDraft;
    }

    // constructor for new article with null id
    public Article(String title, String author, String body, String imagePath, Boolean isDraft) {
        this.title = title;
        this.author = author;
        this.body = body;
        this.imagePath = imagePath;
        this.tags = new ArrayList<>();
        this.isDraft = isDraft;
    }


    public String getTitle() {return title;}
    public String getAuthor() {return author;}
    public String getBody() {return body;}
    public String getImagePath(){return imagePath;}
    public List<Tag> getTags() {return tags;}
    public boolean isDraft(){return isDraft;}
    public Integer getID() {return id;}

    public void addTag(Tag tag) {
        if (tag == null){
            return;
        }
        if (!tags.contains(tag)) {
            tags.add(tag);
        }
    }
}
