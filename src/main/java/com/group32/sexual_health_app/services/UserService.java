package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import javafx.scene.effect.GaussianBlur;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserService extends BaseService{

    // singleton instance
    private static UserService instance;

    public static UserService getInstance(){
        if (instance == null){
            instance = new UserService();
        }
        return instance;
    }

    private UserService() {}


    public CompletableFuture<HttpResponse<String>> getUserByEmail(String email) {
        String endPoint = "/user?email=eq." + email + "&select=*";

        HttpRequest request = getBaseRequest(endPoint).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

}
