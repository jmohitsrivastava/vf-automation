package com.ventraflow.automation.auth;


public class TokenManager {

    private static String accessToken;

    public static void setToken(String token) {
        accessToken = token;
    }

    public static String getToken() {
        return accessToken;
    }

    public static boolean hasToken() {
        return accessToken != null;
    }
}

