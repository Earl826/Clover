package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

import java.util.UUID;

public class User {

    @SerializedName("user_id")
    UUID userId;
    String username;
    @SerializedName("first_name")
    String firstName;
    @SerializedName("last_name")
    String lastName;
    String email;
    @SerializedName("is_guest")
    Boolean isGuest = false;
    @SerializedName("is_admin")
    Boolean isAdmin = false;
    String address;

    // Creates a user. Defaults to not admin and not guest.
    public User(UUID userId, String username, String firstName, String lastName, String email, String address){
        this.userId = userId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.address = address;
    }

    // Creates a user specifying guest and admin status.
    public User(UUID userId, String username, String firstName, String lastName, String email, Boolean isAdmin, Boolean isGuest, String address){
        this.userId = userId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.isAdmin = isAdmin;
        this.isGuest = isGuest;
        this.address = address;
    }

    public String getFirstName(){
        return firstName;
    }

    public String getFullName() {
        if ((firstName == null || firstName.isEmpty()) &&  (lastName == null || lastName.isEmpty()) ) {
            return username;
        }
        else if (firstName == null || firstName.isEmpty()) {
            return lastName;
        }
        else if(lastName == null || lastName.isEmpty()) {
            return firstName;
        }
        return (firstName + " " + lastName);
    }

    public boolean isGuest(){
        return isGuest != null && isGuest;
    }

    public String getUsername(){
        return username;
    }

    public boolean isAdmin(){
        return isAdmin != null && isAdmin;
    }

    public UUID getUserId(){
        return userId;
    }

    public boolean hasAddress() { return address != null; }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress(){
        return address;
    }
}
