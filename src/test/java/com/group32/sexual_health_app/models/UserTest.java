package com.group32.sexual_health_app.models;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    void testFullName(){
        User user = new User(UUID.randomUUID(), "Jdoe", "John", "Doe", "jdoe@email.com", false, false, null);
        assertEquals("John Doe", user.getFullName());
    }

    @Test
    void testDefaultConstructor() {
        User user = new User(UUID.randomUUID(), "testuser", "test", "user", "test@email.com", null);

        assertFalse(user.isAdmin());
        assertFalse(user.isGuest());
    }

    @Test
    void testFullNameNulls(){
        User user = new User(UUID.randomUUID(), "Jdoe", "John", null, "jdoe@email.com", false, false, null);
        assertEquals("John", user.getFullName());
        User user2 = new User(UUID.randomUUID(), "Jdoe", null, "Doe", "jdoe@email.com", false, false, null);
        assertEquals("Doe", user2.getFullName());
        User user3 = new User(UUID.randomUUID(), "Jdoe", null, null, "jdoe@email.com", false, false, null);
        assertEquals("Jdoe", user3.getFullName());
    }


}
