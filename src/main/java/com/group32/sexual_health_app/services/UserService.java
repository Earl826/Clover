package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import javafx.scene.effect.GaussianBlur;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class UserService {

    // singleton instance
    private static UserService instance;

    public static UserService getInstance(){
        if (instance == null){
            instance = new UserService();
        }
        return instance;
    }

    Gson gson = new Gson();

    public static final String PROJECT_URL = "https://wwducduoknthhmhtvauf.supabase.co/rest/v1";
    public static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind3ZHVjZHVva250aGhtaHR2YXVmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzOTAwMDUsImV4cCI6MjA4MDk2NjAwNX0.6eLgQWV6EPcqTUGFU515juvzX0JhqkdHIxYkTha9Bi8";

    private final HttpClient client = HttpClient.newHttpClient();

    private UserService() {}

    // TODO : use session key instead of anon key
    private HttpRequest.Builder getBaseRequest(String endPoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(PROJECT_URL + endPoint))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Accept-Profile", "app");
    }

    public CompletableFuture<HttpResponse<String>> getUserByEmail(String email) {
        String endPoint = "/user?email=eq." + email + "&select=*";

        HttpRequest request = getBaseRequest(endPoint).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

}
