package com.group32.sexual_health_app.models;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestingKitTest {

    @Test
    void testConstructorWithId() {
        TestingKit kit = new TestingKit(1, "Chlamydia", "Test for Chlamydia");

        assertEquals(1, kit.getID());
        assertEquals("Chlamydia", kit.getTestType());
        assertEquals("Test for Chlamydia", kit.getDescription());
    }

    @Test
    void testConstructorWithoutId() {
        TestingKit kit = new TestingKit("Gonorrhea", "Test for Gonorrhea");

        assertNull(kit.getID());
        assertEquals("Gonorrhea", kit.getTestType());
        assertEquals("Test for Gonorrhea", kit.getDescription());
    }

    @Test
    void testSetters() {
        TestingKit kit = new TestingKit("Type A", "Desc A");

        kit.setTestType("Type B");
        kit.setDescription("Desc B");

        assertEquals("Type B", kit.getTestType());
        assertEquals("Desc B", kit.getDescription());
    }

    @Test
    void testToString() {
        TestingKit kit = new TestingKit(1, "Syphilis", "Desc");

        assertEquals("Syphilis", kit.toString());
    }
}