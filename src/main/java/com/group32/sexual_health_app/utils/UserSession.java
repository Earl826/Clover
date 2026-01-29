package com.group32.sexual_health_app.utils;

import com.group32.sexual_health_app.models.User;

public class UserSession {

    private static UserSession instance;

    private final String authToken;
    private final User user;

    // private constructor
    private UserSession (String authToken, User user){
        this.authToken = authToken;
        this.user = user;
    }

    // gets singleton instance
    public static UserSession getInstance() {
        if (instance == null) {
            throw new IllegalStateException("User session not initialised yet");
        }
        return instance;
    }

    // initialize on login
    public static void initialize(String authToken, User user){
        if (instance != null){
            instance = null;
        }
        instance = new UserSession(authToken, user);
    }

    // clear instance after logout
    public static void clear(){
        instance = null;
    }

    // public getters
    public String getAuthToken() {return authToken;}
    public User getUser() {return user;}

}
