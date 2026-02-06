package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import com.group32.sexual_health_app.models.Article;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.group32.sexual_health_app.models.Tag;

public class KnowledgeBaseService {

    private  static KnowledgeBaseService instance;

    private static final Logger LOGGER = Logger.getLogger(KnowledgeBaseService.class.getName());

    public static KnowledgeBaseService getInstance() {
        if (instance == null){
            instance = new KnowledgeBaseService();
        }
        return instance;
    }

    private KnowledgeBaseService(){
        LOGGER.info("Initializing KnowledgeBaseService");
    }

    Gson gson = new Gson();

    public CompletableFuture<List<Article>> getArticles() {
        HttpRequest request = getBaseRequest("/article_details?select=*").GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        Article[] articlesArray = gson.fromJson(response.body(), Article[].class);
                        LOGGER.info("Retrieved articles from DB: " + articlesArray.length);
                        return Arrays.asList(articlesArray);
                    }
                    else {
                        LOGGER.warning("Failed to retrieve articles from DB: " + response.statusCode());
                    }
                    return new ArrayList<Article>();
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new  ArrayList<Article>();
                });
    }

    public CompletableFuture<List<Tag>> getAllTags() {
        HttpRequest request = getBaseRequest("/tag?select=*").GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        Tag[] tagArray = gson.fromJson(response.body(), Tag[].class);
                        LOGGER.info("Retrieved tags from DB: " + tagArray.length);
                        return Arrays.asList(tagArray);
                    }
                    LOGGER.warning("Failed to retrieve tags from DB: " + response.statusCode());
                    return new ArrayList<Tag>();
                }).exceptionally(ex -> {
                   LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                   return new ArrayList<>();
                });
    }

    public static final String PROJECT_URL = "https://wwducduoknthhmhtvauf.supabase.co/rest/v1";
    public static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind3ZHVjZHVva250aGhtaHR2YXVmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzOTAwMDUsImV4cCI6MjA4MDk2NjAwNX0.6eLgQWV6EPcqTUGFU515juvzX0JhqkdHIxYkTha9Bi8";

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpRequest.Builder getBaseRequest(String endPoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(PROJECT_URL + endPoint))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Accept-Profile", "app");
    }



}
