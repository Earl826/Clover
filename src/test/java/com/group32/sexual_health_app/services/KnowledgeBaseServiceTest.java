package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.utils.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class KnowledgeBaseServiceTest {

    @Mock
    private HttpClient mockClient = mock(HttpClient.class);
    @Mock
    private HttpResponse<String> mockResponse;

    private HttpClient originalClient;

    @BeforeEach
    void setUp() {
        originalClient = BaseService.client;
        BaseService.client = mockClient;
    }

    @AfterEach
    void tearDown() {
        BaseService.client = originalClient;
    }


    @Test
    void testFetchArticles() throws IOException, InterruptedException, ExecutionException {
        String mockJsonResponse = """
                [
                    {
                        "article_id": 1,
                        "title": "Test article 1",
                        "author": "Dr John Doe",
                        "body": "This is an example article",
                        "image_path": "",
                        "tags": [
                            {
                                "tag_id": 1,
                                "tag_name": "Bisexual"
                            },
                            {
                                "tag_id": 3,
                                "tag_name": "Straight"
                            }
                        ],
                        "is_draft": false
                    },
                    {
                        "article_id": 3,
                        "title": "Test article 2",
                        "author": "Dr Joe Bloggs",
                        "body": "This is another example article",
                        "image_path": null,
                        "tags": [],
                        "is_draft": true
                    }
                ]""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);
        when(mockClient.sendAsync(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(CompletableFuture.completedFuture(mockResponse));

        List<Article> articles = KnowledgeBaseService.getInstance().getArticles().get();

        Article a1 = articles.get(0);
        Article a2 = articles.get(1);

        assertEquals(2, articles.size());

        assertEquals(1, a1.getID());
        assertEquals(3, a2.getID());
        assertEquals("Test article 1", a1.getTitle());
        assertEquals("Test article 2", a2.getTitle());
        assertEquals("This is an example article", a1.getBody());
        assertEquals("This is another example article", a2.getBody());
        assertEquals("Dr John Doe", a1.getAuthor());
        assertEquals("Dr Joe Bloggs", a2.getAuthor());
        assertEquals(2, a1.getTags().size());
        assertTrue(a2.getTags().isEmpty());

    }


    @Test
    void testFetchTags() throws IOException, InterruptedException, ExecutionException {
        String mockJsonResponse = """
                [
                    {
                        "tag_id": 1,
                        "tag_name": "Bisexual"
                    },
                    {
                        "tag_id": 3,
                        "tag_name": "Straight"
                    }
                ]""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);
        when(mockClient.sendAsync(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(CompletableFuture.completedFuture(mockResponse));

        List<Tag> tags = KnowledgeBaseService.getInstance().getAllTags().get();

        assertEquals(2, tags.size());
        Tag tag1 =  tags.get(0);
        Tag tag2 =  tags.get(1);

        assertEquals("Bisexual",  tag1.getName());
        assertEquals("Straight", tag2.getName());

    }






}
