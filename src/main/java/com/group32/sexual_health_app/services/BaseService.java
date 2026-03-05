package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.group32.sexual_health_app.utils.LocalDateTimeAdapter;
import com.group32.sexual_health_app.utils.UserSession;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseService {

    protected static final Logger LOGGER = Logger.getLogger(BaseService.class.getName());
    // TODO : make final. only final so unit tests work.
    protected static HttpClient client = HttpClient.newHttpClient();

    protected static String PROJECT_URL;
    protected static String API_KEY;
    protected static String AUTH_URL;

    Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    // fetches the supabase keys from the configuration file
    static {
        Properties props = new Properties();
        try (InputStream input = BaseService.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                LOGGER.log(Level.SEVERE, "Unable to find config.properties");
            } else {
                props.load(input);
                PROJECT_URL = props.getProperty("supabase.url");
                API_KEY = props.getProperty("supabase.key");
                AUTH_URL = props.getProperty("supabase.auth");
                LOGGER.info("Configuration loaded successfully.");
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error loading configuration", ex);
        }
    }

    protected HttpRequest.Builder getBaseRequest(String endPoint){
        return getBaseRequest(endPoint, "app");
    }

    // Creates standard Http request for accessing the supabase database
    protected HttpRequest.Builder getBaseRequest(String endPoint, String schema){
        String token = API_KEY;
        UserSession session = UserSession.getInstance();

        if (session != null && session.getAuthToken() != null){
            token = session.getAuthToken();
        }

        String url = endPoint.startsWith("http") ? endPoint : PROJECT_URL + endPoint;

        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + token)
                .header("Accept-Profile", schema)
                .header("Content-Profile", schema);
    }

    // creates standard Http request for accessing supabase authentication
    protected  HttpRequest.Builder getAuthRequest(String endPoint){
        String url = endPoint.startsWith("http") ? endPoint : AUTH_URL + endPoint;

        String token = API_KEY;
        UserSession session = UserSession.getInstance();

        if (session != null && session.getAuthToken() != null){
            token = session.getAuthToken();
        }

        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + token)
                .header("Accept-Profile", "app");
    }
}
