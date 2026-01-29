package com.group32.sexual_health_app.services;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;


public class AuthService {

    // TODO: convert into singleton

    public static final String PROJECT_URL = "https://wwducduoknthhmhtvauf.supabase.co/rest/v1";
    public static final String AUTH_URL = "https://wwducduoknthhmhtvauf.supabase.co/auth/v1";
    public static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind3ZHVjZHVva250aGhtaHR2YXVmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjUzOTAwMDUsImV4cCI6MjA4MDk2NjAwNX0.6eLgQWV6EPcqTUGFU515juvzX0JhqkdHIxYkTha9Bi8";
    private final HttpClient client = HttpClient.newHttpClient();


    private HttpRequest.Builder getBaseRequest(String endPoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(PROJECT_URL + endPoint))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Accept-Profile", "app");
    }

    public boolean login(String email, String password){

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AUTH_URL + "/token?grant_type=password"))
                .header("apikey", API_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject jsonResponse = new Gson().fromJson(response.body(), JsonObject.class);
                String token = jsonResponse.get("access_token").getAsString();


                // TODO: initialise session by fetching user from the database.
                //UserSession.initialize(token, new User());

                return true;
            }


        } catch (IOException | InterruptedException e) {
            return false;
        }

        return true;
    }


}
