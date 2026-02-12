package com.group32.sexual_health_app.models;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    void testFullName(){
        User user = new User(UUID.randomUUID(), "Jdoe", "John", "Doe", "jdoe@email.com", false, false);
        assertEquals("John Doe", user.getFullName());
    }
}
