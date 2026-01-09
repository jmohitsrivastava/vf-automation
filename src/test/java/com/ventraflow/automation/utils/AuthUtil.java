package com.ventraflow.automation.utils;

import com.ventraflow.automation.models.authmodels.LoginRequest;
import com.ventraflow.automation.models.authmodels.LoginResponse;
import com.ventraflow.automation.services.authservices.LoginService;
import io.restassured.response.Response;

public class AuthUtil {

    // Static token shared across all tests
    private static volatile String token;

    // Lock for thread-safety
    private static final Object lock = new Object();

    /**
     * Get token for tests.
     * - Generates token only once.
     * - Reuses the same token for all tests.
     */
    public static String getToken(){
        if (token == null) {
            System.out.println(token);
            synchronized (lock) {
                if (token == null) {
                    try {
                        LoginService service = new LoginService();
                        LoginRequest request = new LoginRequest(
                                ConfigReader.get("email"),
                                ConfigReader.get("password")
                        );

                        Response response = service.login(request);

                        if (response.statusCode() == 429) {
                            throw new RuntimeException("Rate limit exceeded. Wait before retrying.");
                        }

                        token = response.as(LoginResponse.class)
                                .getTokens()
                                .getAccess()
                                .getToken();

                        System.out.println("[AuthUtil] Token generated: " + token);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to get token: " + e.getMessage(), e);
                    }
                }
            }
        }
        return token;
    }


    /**
     * Optional: Clear token at the end of suite if needed
     */
    public static void clearToken() {
        synchronized (lock) {
            token = null;
        }
    }
}
