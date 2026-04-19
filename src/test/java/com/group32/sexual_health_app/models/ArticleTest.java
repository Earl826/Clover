package com.group32.sexual_health_app.models;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ArticleTest {

    @Test
    void testAddTag(){
        Article a = new Article("title", "author", "body", "imagepath", true, null);
        assertTrue(a.getTags().isEmpty());

        a.addTag(new Tag("new tag"));
        assertEquals(1, a.getTags().size());
    }

    @Test
    void testAddDuplicateTag(){
        Article a = new Article("title", "author", "body", "imagepath", true, null);
        a.addTag(new Tag("new tag"));
        a.addTag(new Tag("new tag"));

        assertEquals(1, a.getTags().size());
    }

    @Test
    void testSerialisationNoId(){
        Article a = new Article("title", "author", "body", "imagepath", true, null);
        a.addTag(new Tag("tag"));
        a.addTag(new Tag("tag2"));

        Gson gson = new Gson();
        gson.toJson(a);

        String expected = """
                {
                    "title": "title",
                    "author": "author",
                    "body": "body",
                    "image_path": "imagepath",
                    "is_draft": true,
                    "tags": [
                        {
                            "tag_name": "tag"
                        },
                        {
                            "tag_name": "tag2"
                        }
                    ]
                }""".replaceAll("\n", "").replaceAll(" ", "");

        assertEquals(expected, gson.toJson(a));
    }

    @Test
    void testSerialisationWithId(){
        Article a = new Article(16,"title", "author", "body", "imagepath", false, null);
        a.addTag(new Tag("tag"));
        a.addTag(new Tag("tag2"));

        Gson gson = new Gson();
        gson.toJson(a);

        String expected = """
                {
                    "article_id": 16,
                    "title": "title",
                    "author": "author",
                    "body": "body",
                    "image_path": "imagepath",
                    "is_draft": false,
                    "tags": [
                        {
                            "tag_name": "tag"
                        },
                        {
                            "tag_name": "tag2"
                        }
                    ]
                }""".replaceAll("\n", "").replaceAll(" ", "");

        assertEquals(expected, gson.toJson(a));
    }

    @Test
    void testDeserialisationWithId(){
        String json = """
                {
                    "article_id": 16,
                    "title": "title",
                    "author": "author",
                    "body": "body",
                    "image_path": "imagepath",
                    "is_draft": false,
                    "tags": [
                        {
                            "tag_name": "tag"
                        },
                        {
                            "tag_name": "tag2"
                        }
                    ]
                }""";
        Gson gson = new Gson();
        Article a = gson.fromJson(json, Article.class);
        assertEquals(16, a.getID());
        assertEquals("title", a.getTitle());
        assertEquals("author", a.getAuthor());
        assertEquals("body", a.getBody());
        assertEquals("imagepath", a.getImagePath());
        assertFalse(a.isDraft());
        assertEquals(2, a.getTags().size());
    }

    @Test
    void testDeserialisationNoId(){
        String json = """
                {
                    "title": "title",
                    "author": "author",
                    "body": "body",
                    "image_path": "imagepath",
                    "is_draft": false,
                    "tags": [
                        {
                            "tag_name": "tag"
                        },
                        {
                            "tag_name": "tag2"
                        }
                    ]
                }""";
        Gson gson = new Gson();
        Article a = gson.fromJson(json, Article.class);
        assertNull(a.getID());
        assertEquals("title", a.getTitle());
        assertEquals("author", a.getAuthor());
        assertEquals("body", a.getBody());
        assertEquals("imagepath", a.getImagePath());
        assertFalse(a.isDraft());
        assertEquals(2, a.getTags().size());
    }

    @Test
    void testAddNullTag() {
        Article a = new Article("title", "author", "body", "img", true, null);
        a.addTag(null);
         assertTrue(a.getTags().isEmpty());
    }

    @Test
    void testConstructorWithNulls() {
        Article a = new Article(null, null, null, null, false, null);
        assertNull(a.getTitle());
        assertNotNull(a.getTags());
    }

    @Test
    void testDeserializationMissingIsDraft() {
        String json = """
                {
                    "title": "no draft field"
                }""";
        Article a = new Gson().fromJson(json, Article.class);
        assertFalse(a.isDraft());
    }

    @Test
    void testDeserializationEmptyJson(){
        String json = "{}";
        Article a = new Gson().fromJson(json, Article.class);
        assertNull(a.getTitle());
        assertFalse(a.isDraft());

    }


}
