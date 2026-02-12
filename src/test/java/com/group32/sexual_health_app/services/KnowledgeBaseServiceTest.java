package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.utils.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import static org.mockito.Mockito.mock;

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






}
