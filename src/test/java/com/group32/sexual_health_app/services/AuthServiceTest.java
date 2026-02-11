package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.utils.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;

public class AuthServiceTest {

    @Mock
    private HttpClient mockClient;
    @Mock
    private HttpResponse<String> mockResponse;

    private HttpClient originalClient;

    @BeforeEach
    void setUp() {
        originalClient = BaseService.client;
        BaseService.client = mockClient;
        UserSession.clear();
    }

    @AfterEach
    void tearDown() {
        BaseService.client = originalClient;
        UserSession.clear();
    }

}
