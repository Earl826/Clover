package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    @Mock
    private HttpClient mockClient = mock(HttpClient.class);
    @Mock
    private HttpResponse<String> mockResponse;

    private HttpClient originalClient;
    private User testUser;

    @BeforeEach
    void setUp() {
        originalClient = BaseService.client;
        BaseService.client = mockClient;
        testUser = new User(UUID.randomUUID(), "jdoe", "John", "Doe", "jdoe@email.com", false, false, "Old Address");
        UserSession.initialize("dummy_token", testUser);
    }

    @AfterEach
    void tearDown() {
        BaseService.client = originalClient;
        UserSession.clear();
    }

    @Test
    void testUpdateUserAddressSuccess() throws IOException, InterruptedException {

        String mockJsonResponse = """
                {
                    "id": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                    "aud": "authenticated",
                    "role": "authenticated",
                    "email": "jode@email.com",
                    "email_confirmed_at": "2026-02-11T10:32:18.673489Z",
                    "phone": "",
                    "confirmed_at": "2026-02-11T10:32:18.673489Z",
                    "last_sign_in_at": "2026-03-05T17:22:26.472693Z",
                    "app_metadata": {
                        "provider": "email",
                        "providers": [
                            "email"
                        ]
                    },
                    "user_metadata": {
                        "address": "123 New Street",
                        "email": "jode@email.com",
                        "email_verified": true,
                        "first_name": "John",
                        "gender": "Male",
                        "is_ad": false,
                        "is_guest": false,
                        "last_name": "Doe",
                        "phone_verified": false,
                        "sexuality": "Heterosexual",
                        "sub": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                        "username": "jdoe"
                    },
                    "identities": [
                        {
                            "identity_id": "75818415-bb74-4a4b-8ed1-8390b0421e03",
                            "id": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                            "user_id": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                            "identity_data": {
                                "address": "123 New Street",
                                "email": "jdoe@email.com",
                                "email_verified": false,
                                "first_name": "John",
                                "gender": "Male",
                                "is_ad": false,
                                "is_guest": false,
                                "last_name": "Doe",
                                "phone_verified": false,
                                "sexuality": "Heterosexual",
                                "sub": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                                "username": "jdoe"
                            },
                            "provider": "email",
                            "last_sign_in_at": "2026-02-11T10:32:18.641531Z",
                            "created_at": "2026-02-11T10:32:18.641587Z",
                            "updated_at": "2026-02-11T10:32:18.641587Z",
                            "email": "jdoe@email.com"
                        }
                    ],
                    "created_at": "2026-02-11T10:32:18.568906Z",
                    "updated_at": "2026-03-05T17:22:33.067237Z",
                    "is_anonymous": false
                }""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);
        when(mockClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(mockResponse);

        boolean result = UserService.getInstance().updateUserAddress("123 New Street");

        assertTrue(result);
        assertEquals("123 New Street", UserSession.getInstance().getUser().getAddress());
    }

    @Test
    void testUpdateUserAddressFailure() throws IOException, InterruptedException {
        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Internal Server Error");
        when(mockClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(mockResponse);

        boolean result = UserService.getInstance().updateUserAddress("123 New Street");

        assertFalse(result);
        assertEquals("Old Address", UserSession.getInstance().getUser().getAddress());
    }

    @Test
    void testUpdateUserAddressGuestUser() {
        UserSession.clear();

        boolean result = UserService.getInstance().updateUserAddress("123 New Street");
        assertFalse(result);
    }
}