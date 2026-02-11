package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.utils.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentMatchers;
import org.mockito.Mock;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthServiceTest {

    @Mock
    private HttpClient mockClient = mock(HttpClient.class);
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

    @Test
    void testLoginSuccess() throws IOException, InterruptedException {
        String mockSuccessJson = """
                {
                    "access_token": "eyJhbGciOiJIUzI1NiIsImtpZCI6IngvYXRpbXlXcDFJaCtWTWIiLCJ0eXAiOiJKV1QifQ.eyJpc3MiOiJodHRwczovL3d3ZHVjZHVva250aGhtaHR2YXVmLnN1cGFiYXNlLmNvL2F1dGgvdjEiLCJzdWIiOiIzYTg2YTgyNi1jNzU3LTQ4YzAtYmRlOC1iNjI2MmJmYzEzYWIiLCJhdWQiOiJhdXRoZW50aWNhdGVkIiwiZXhwIjoxNzcwODA5NTUwLCJpYXQiOjE3NzA4MDU5NTAsImVtYWlsIjoiZXhhbXBsZUBlbWFpbC5jb20iLCJwaG9uZSI6IiIsImFwcF9tZXRhZGF0YSI6eyJwcm92aWRlciI6ImVtYWlsIiwicHJvdmlkZXJzIjpbImVtYWlsIl19LCJ1c2VyX21ldGFkYXRhIjp7ImFkZHJlc3MiOiJzb21ld2hlcmUiLCJlbWFpbCI6ImV4YW1wbGVAZW1haWwuY29tIiwiZW1haWxfdmVyaWZpZWQiOnRydWUsImZpcnN0X25hbWUiOiJKb2UiLCJnZW5kZXIiOiJNYWxlIiwiaXNfYWQiOmZhbHNlLCJpc19ndWVzdCI6ZmFsc2UsImxhc3RfbmFtZSI6IkJsb2dncyIsInBob25lX3ZlcmlmaWVkIjpmYWxzZSwic2V4dWFsaXR5IjoiSGV0ZXJvc2V4dWFsIiwic3ViIjoiM2E4NmE4MjYtYzc1Ny00OGMwLWJkZTgtYjYyNjJiZmMxM2FiIiwidXNlcm5hbWUiOiJleGFtcGxlIn0sInJvbGUiOiJhdXRoZW50aWNhdGVkIiwiYWFsIjoiYWFsMSIsImFtciI6W3sibWV0aG9kIjoicGFzc3dvcmQiLCJ0aW1lc3RhbXAiOjE3NzA4MDU5NTB9XSwic2Vzc2lvbl9pZCI6IjBjMTYwZDIwLTBjZmMtNDIwNy04MzlhLTIxMjc5NDZmNGZlZiIsImlzX2Fub255bW91cyI6ZmFsc2V9._bWplDI6DhaAIN_Y3LNMLViEGZccuK_AkXVG7v2P7co",
                    "token_type": "bearer",
                    "expires_in": 3600,
                    "expires_at": 1770809550,
                    "refresh_token": "vql2dxjewcz6",
                    "user": {
                        "id": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                        "aud": "authenticated",
                        "role": "authenticated",
                        "email": "example@email.com",
                        "email_confirmed_at": "2026-02-11T10:32:18.673489Z",
                        "phone": "",
                        "confirmed_at": "2026-02-11T10:32:18.673489Z",
                        "last_sign_in_at": "2026-02-11T10:32:30.754302381Z",
                        "app_metadata": {
                            "provider": "email",
                            "providers": [
                                "email"
                            ]
                        },
                        "user_metadata": {
                            "address": "somewhere",
                            "email": "example@email.com",
                            "email_verified": true,
                            "first_name": "Joe",
                            "gender": "Male",
                            "is_ad": false,
                            "is_guest": false,
                            "last_name": "Bloggs",
                            "phone_verified": false,
                            "sexuality": "Heterosexual",
                            "sub": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                            "username": "example"
                        },
                        "identities": [
                            {
                                "identity_id": "75818415-bb74-4a4b-8ed1-8390b0421e03",
                                "id": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                                "user_id": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                                "identity_data": {
                                    "address": "somewhere",
                                    "email": "example@email.com",
                                    "email_verified": false,
                                    "first_name": "Joe",
                                    "gender": "Male",
                                    "is_ad": false,
                                    "is_guest": false,
                                    "last_name": "Bloggs",
                                    "phone_verified": false,
                                    "sexuality": "Heterosexual",
                                    "sub": "3a86a826-c757-48c0-bde8-b6262bfc13ab",
                                    "username": "example"
                                },
                                "provider": "email",
                                "last_sign_in_at": "2026-02-11T10:32:18.641531Z",
                                "created_at": "2026-02-11T10:32:18.641587Z",
                                "updated_at": "2026-02-11T10:32:18.641587Z",
                                "email": "example@email.com"
                            }
                        ],
                        "created_at": "2026-02-11T10:32:18.568906Z",
                        "updated_at": "2026-02-11T10:32:30.760418Z",
                        "is_anonymous": false
                    },
                    "weak_password": null
                }""";

        mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockSuccessJson);
        when(mockClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(mockResponse);

        boolean result = AuthService.getInstance().login("example@email.com", "password");
        assertTrue(result);
        assertNotNull(UserSession.getInstance());
        assertEquals("Joe", UserSession.getInstance().getUser().getFirstName());
        assertEquals("eyJhbGciOiJIUzI1NiIsImtpZCI6IngvYXRpbXlXcDFJaCtWTWIiLCJ0eXAiOiJKV1QifQ.eyJpc3MiOiJodHRwczovL3d3ZHVjZHVva250aGhtaHR2YXVmLnN1cGFiYXNlLmNvL2F1dGgvdjEiLCJzdWIiOiIzYTg2YTgyNi1jNzU3LTQ4YzAtYmRlOC1iNjI2MmJmYzEzYWIiLCJhdWQiOiJhdXRoZW50aWNhdGVkIiwiZXhwIjoxNzcwODA5NTUwLCJpYXQiOjE3NzA4MDU5NTAsImVtYWlsIjoiZXhhbXBsZUBlbWFpbC5jb20iLCJwaG9uZSI6IiIsImFwcF9tZXRhZGF0YSI6eyJwcm92aWRlciI6ImVtYWlsIiwicHJvdmlkZXJzIjpbImVtYWlsIl19LCJ1c2VyX21ldGFkYXRhIjp7ImFkZHJlc3MiOiJzb21ld2hlcmUiLCJlbWFpbCI6ImV4YW1wbGVAZW1haWwuY29tIiwiZW1haWxfdmVyaWZpZWQiOnRydWUsImZpcnN0X25hbWUiOiJKb2UiLCJnZW5kZXIiOiJNYWxlIiwiaXNfYWQiOmZhbHNlLCJpc19ndWVzdCI6ZmFsc2UsImxhc3RfbmFtZSI6IkJsb2dncyIsInBob25lX3ZlcmlmaWVkIjpmYWxzZSwic2V4dWFsaXR5IjoiSGV0ZXJvc2V4dWFsIiwic3ViIjoiM2E4NmE4MjYtYzc1Ny00OGMwLWJkZTgtYjYyNjJiZmMxM2FiIiwidXNlcm5hbWUiOiJleGFtcGxlIn0sInJvbGUiOiJhdXRoZW50aWNhdGVkIiwiYWFsIjoiYWFsMSIsImFtciI6W3sibWV0aG9kIjoicGFzc3dvcmQiLCJ0aW1lc3RhbXAiOjE3NzA4MDU5NTB9XSwic2Vzc2lvbl9pZCI6IjBjMTYwZDIwLTBjZmMtNDIwNy04MzlhLTIxMjc5NDZmNGZlZiIsImlzX2Fub255bW91cyI6ZmFsc2V9._bWplDI6DhaAIN_Y3LNMLViEGZccuK_AkXVG7v2P7co"
        , UserSession.getInstance().getAuthToken());
    }

    @Test
    void testLoginFailureIncorrectPassword() throws IOException, InterruptedException {
        String mockResponseJson = """
                {
                    "code": 400,
                    "error_code": "invalid_credentials",
                    "msg": "Invalid login credentials"
                }""";
        mockResponse = mock(HttpResponse.class);

        when(mockResponse.statusCode()).thenReturn(400);
        when(mockResponse.body()).thenReturn(mockResponseJson);
        when(mockClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any())).thenReturn(mockResponse);

        assertFalse(AuthService.getInstance().login("example@email.com", "passwor"));
        assertNull(UserSession.getInstance().getAuthToken());
        assertTrue(UserSession.getInstance().getUser().isGuest());

    }


}
