package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.Article;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.group32.sexual_health_app.models.Tag;

public class KnowledgeBaseService extends BaseService{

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

    /**
     * Fetches all articles from the database
     * @return CompletableFuture that when complete gives the list of articles.
     */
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
                    return new  ArrayList<>();
                });
    }

    /**
     * Fetches all available tags from the database.
     * @return CompletableFuture containing the list of tags.
     */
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


    /**
     * Inserts or Updates an article in the database.
     * @param a Article to Upsert. If the article has an id it will update, else it will insert.
     */
    public void upsertArticle(Article a) {
        String body = gson.toJson(a);
        JsonObject article_data = new JsonObject();
        article_data.add("article_data", gson.fromJson(body, JsonObject.class));

        try{
            HttpRequest request = getBaseRequest("/rpc/upsert_article")
                    .POST(HttpRequest.BodyPublishers.ofString(article_data.toString()))
                    .build();

            HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
            LOGGER.info("Upserted article: " + response.body());
        }
        catch(Exception e){
            LOGGER.log(Level.SEVERE, e.getMessage(), e);
        }

    }

    /**
     * Removes an article from the database
     * @param article_id The id of the article to remove.
     */
    public void deleteArticle(int article_id){
        JsonObject data = new JsonObject();
        data.addProperty("id", article_id);
        try{
            HttpRequest request = getBaseRequest("/rpc/delete_article")
                    .POST(HttpRequest.BodyPublishers.ofString(data.toString()))
                    .build();

            HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
            LOGGER.info("Deleted article: " + response.body());
        }
        catch(Exception e){
            LOGGER.log(Level.SEVERE, e.getMessage(), e);
        }
    }
}
