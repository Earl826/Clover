package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.TestingKit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TestKitServiceTest {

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
    void testGetTestKitsSuccess() throws ExecutionException, InterruptedException {
        String mockJsonResponse = """
                [
                    {
                        "kit_id": 5,
                        "name": "Chlamydia",
                        "description": "Test for Chlamydia"
                    },
                    {
                        "kit_id": 7,
                        "name": "Gonorrhea",
                        "description": "Test for Gonorrhea"
                    }
                ]""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);
        when(mockClient.sendAsync(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(CompletableFuture.completedFuture(mockResponse));

        List<TestingKit> kits = TestKitService.getInstance().getTestKits().get();

        assertEquals(2, kits.size());
        assertEquals(5, kits.get(0).getID());
        assertEquals("Chlamydia", kits.get(0).getTestType());
        assertEquals(7, kits.get(1).getID());
    }

    @Test
    void testGetTestKitsFailure() throws ExecutionException, InterruptedException {
        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(404);
        when(mockClient.sendAsync(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(CompletableFuture.completedFuture(mockResponse));

        List<TestingKit> kits = TestKitService.getInstance().getTestKits().get();

        assertTrue(kits.isEmpty());
    }
}