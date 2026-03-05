package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.Notification;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class NotificationServiceTest {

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
        UserSession.clear();
    }

    @Test
    void testGetAllNotificationsSuccess() throws ExecutionException, InterruptedException {
        User testUser = new User(UUID.randomUUID(), "jdoe", "John", "Doe", "jdoe@email.com", false, false, "Address");
        UserSession.initialize("dummy_token", testUser);

        String mockJsonResponse = """
                [
                    {
                        "notification_id": 1,
                        "date": "2026-03-04T13:27:20.099Z",
                        "title": "Notification",
                        "body": "yep",
                        "user_id": "ef2b36a7-fb79-4f1c-983c-2d41b2c12345",
                        "read": false
                    },
                    {
                        "notification_id": 2,
                        "date": "2026-03-04T15:45:01.448Z",
                        "title": "potato!",
                        "body": "seffdasfsef",
                        "user_id": "ef2b36a7-fb79-4f1c-983c-2d41b2c12345",
                        "read": true
                    }
                ]""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);
        when(mockClient.sendAsync(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(CompletableFuture.completedFuture(mockResponse));

        List<Notification> notifications = NotificationService.getInstance().getAllNotifications().get();

        assertEquals(2, notifications.size());
        assertEquals("Notification", notifications.get(0).getTitle());
        assertFalse(notifications.get(0).isRead());

        assertEquals("potato!", notifications.get(1).getTitle());
        assertTrue(notifications.get(1).isRead());
    }

    @Test
    void testGetAllNotificationsNotLoggedIn() throws ExecutionException, InterruptedException {
        UserSession.clear();

        List<Notification> notifications = NotificationService.getInstance().getAllNotifications().get();

        assertTrue(notifications.isEmpty());
    }
}