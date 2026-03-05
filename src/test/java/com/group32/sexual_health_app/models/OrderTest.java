package com.group32.sexual_health_app.models;

import com.google.gson.Gson;
import com.group32.sexual_health_app.utils.OrderStatus;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    @Test
    void testConstructorWithValidStatus() {
        User user = new User(UUID.randomUUID(), "jdoe", "John", "Doe", "jdoe@email.com", "Jdoe Street");
        TestingKit kit = new TestingKit(1, "Kit A", "Desc A");

        Order order = new Order(10, user, kit, "Negative", "Processed");

        assertEquals(10, order.getID());
        assertEquals(user, order.getOrderedBy());
        assertEquals(kit, order.getKit());
        assertEquals(OrderStatus.Processed, order.getStatus());
    }

    @Test
    void testConstructorThrowsExceptionOnInvalidStatus() {
        User user = new User(UUID.randomUUID(), "jdoe", "John", "Doe", "jdoe@email.com", "Jdoe Street");
        TestingKit kit = new TestingKit(1, "Kit A", "Desc A");

        assertThrows(IllegalArgumentException.class, () -> {
            new Order(10, user, kit, "Negative", "InvalidStatusName");
        });
    }

    @Test
    void testConstructorWithoutId() {
        User user = new User(UUID.randomUUID(), "jdoe", "John", "Doe", "jdoe@email.com", "Jdoe Street");
        TestingKit kit = new TestingKit(1, "Kit A", "Desc A");

        Order order = new Order(user, kit);

        assertNull(order.getID());
        assertEquals(user, order.getOrderedBy());
        assertEquals(kit, order.getKit());
        assertEquals(OrderStatus.Ordered, order.getStatus());
    }

    @Test
    void testOrderSerialization() {
        UUID userId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        User user = new User(userId, "jdoe", "John", "Doe", "jdoe@email.com", "Jdoe Street");
        TestingKit kit = new TestingKit(5, "Chlamydia", "description");

        Order order = new Order(15, user, kit, "Negative", "Processed");

        Gson gson = new Gson();
        String json = gson.toJson(order);

        assertTrue(json.contains("\"order_id\":15"));
        assertTrue(json.contains("\"ordered_by\":{"));
        assertTrue(json.contains("\"user_id\":\"123e4567-e89b-12d3-a456-426614174000\""));
        assertTrue(json.contains("\"kit_id\":5"));
        assertTrue(json.contains("\"status\":\"Processed\""));
    }

    @Test
    void testOrderDeserialization() {
        String json = """
                {
                    "order_id": 99,
                    "ordered_by": {
                        "user_id": "123e4567-e89b-12d3-a456-426614174000",
                        "username": "jdoe"
                    },
                    "kit": {
                        "kit_id": 2,
                        "name": "Gonorrhea",
                        "description": "description"
                    },
                    "result": "Positive",
                    "status": "Processed"
                }""";

        Gson gson = new Gson();
        Order order = gson.fromJson(json, Order.class);

        assertEquals(99, order.getID());
        assertEquals(OrderStatus.Processed, order.getStatus());
        assertEquals("Positive", order.getResult());

        assertNotNull(order.getOrderedBy());
        assertEquals("jdoe", order.getOrderedBy().getUsername());

        assertNotNull(order.getKit());
        assertEquals(2, order.getKit().getID());
        assertEquals("Gonorrhea", order.getKit().getTestType());
    }
}