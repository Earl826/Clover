package com.group32.sexual_health_app.models;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class NotificationTest {

    @Test
    void testConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        Notification notification = new Notification("Test Title", "Test Body", now, false);

        assertEquals("Test Title", notification.getTitle());
        assertEquals("Test Body", notification.getBody());
        assertEquals(now, notification.getDate());
        assertFalse(notification.isRead());
    }

    @Test
    void testReadMethod() {
        Notification notification = new Notification("Title", "Body", LocalDateTime.now(), false);
        assertFalse(notification.isRead());

        notification.read();
        assertTrue(notification.isRead());
    }

    @Test
    void testTestingKitSerialization() {
        TestingKit kit = new TestingKit(3, "Syphilis", "test");
        Gson gson = new Gson();

        String expected = """
                {
                    "kit_id": 3,
                    "name": "Syphilis",
                    "description": "test"
                }""".replaceAll("\n", "").replaceAll(" ", "");

        assertEquals(expected, gson.toJson(kit));
    }

    @Test
    void testTestingKitDeserialization() {
        String json = """
                {
                    "kit_id": 8,
                    "name": "HIV",
                    "description": "Standard HIV test"
                }""";

        Gson gson = new Gson();
        TestingKit kit = gson.fromJson(json, TestingKit.class);

        assertEquals(8, kit.getID());
        assertEquals("HIV", kit.getTestType());
        assertEquals("Standard HIV test", kit.getDescription());
    }
}