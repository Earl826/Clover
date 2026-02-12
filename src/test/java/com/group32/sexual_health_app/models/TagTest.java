package com.group32.sexual_health_app.models;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TagTest {

    @Test
    void testName() {
        Tag tag = new Tag("name");
        assertEquals("name", tag.getName());
    }

    @Test
    void testEquals(){
        Tag tag = new Tag("name");
        Tag tag2 = new Tag("name");
        assertEquals(tag, tag2);
    }

}
