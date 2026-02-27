package com.group32.sexual_health_app.utils;
import com.group32.sexual_health_app.models.User;
import java.util.UUID;

public class UserSession {


    private static UserSession instance;

    private final String authToken;
    private final User user;

    // private constructor
    private UserSession (String authToken, User user){
        this.authToken = authToken;
        this.user = user;
    }

    // Guest
    private UserSession(){
        authToken = null;
        user = new User(UUID.randomUUID(), "Guest", "Guest", "Guest", "Guest", false, true, null);
    }

    // gets singleton instance
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    // initialize on login
    public static void initialize(String authToken, User user){
        instance = new UserSession(authToken, user);
    }

    // clear instance after logout
    public static void clear(){
        instance = null;
    }

    // public getters
    public String getAuthToken() { return authToken;}
    public User getUser() {return user;}

}
