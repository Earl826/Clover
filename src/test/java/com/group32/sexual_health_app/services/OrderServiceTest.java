package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.utils.OrderStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import java.io.IOException;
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

public class OrderServiceTest {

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
    void testGetAllOrders() throws ExecutionException, InterruptedException {
        String mockJsonResponse = """
                [
                    {
                        "order_data": {
                            "order_id": 1,
                            "ordered_by": { "user_id": "ef2b36a7-fb79-4f1c-983c-2d41b2c12345", "username": "user1" },
                            "kit": { "kit_id": 5, "name": "Kit A" },
                            "status": "Processed",
                            "result": "yeah"
                        }
                    },
                    {
                        "order_data": {
                            "order_id": 2,
                            "ordered_by": { "user_id": "afd6e6e4-ab23-4c4a-89e1-30521f123456", "username": "user2" },
                            "kit": { "kit_id": 7, "name": "Kit B" },
                            "status": "Ordered"
                        }
                    }
                ]""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);
        when(mockClient.sendAsync(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(CompletableFuture.completedFuture(mockResponse));

        List<Order> orders = OrderService.getInstance().getAllOrders().get();

        assertEquals(2, orders.size());
        assertEquals(1, orders.get(0).getID());
        assertEquals(OrderStatus.Processed, orders.get(0).getStatus());
        assertEquals(OrderStatus.Ordered, orders.get(1).getStatus());
    }

    @Test
    void testUpdateStatusSuccess() throws IOException, InterruptedException {
        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(204);
        when(mockClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(mockResponse);

        boolean result = OrderService.getInstance().updateStatus(1, "Processed");
        assertTrue(result);
    }

    @Test
    void testUpdateStatusFailure() throws IOException, InterruptedException {
        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(400);
        when(mockResponse.body()).thenReturn("Bad Request");
        when(mockClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(mockResponse);

        boolean result = OrderService.getInstance().updateStatus(1, "Processed");
        assertFalse(result);
    }
}