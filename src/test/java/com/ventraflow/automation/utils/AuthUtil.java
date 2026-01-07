package com.ventraflow.automation.utils;

import com.ventraflow.automation.models.LoginRequest;
import com.ventraflow.automation.models.LoginResponse;
import com.ventraflow.automation.services.LoginService;

public class AuthUtil {

    private static String token;

    public static String getToken() {
        if (token == null) {
            LoginService service = new LoginService();
            LoginRequest request = new LoginRequest(
                    ConfigReader.get("email"),
                    ConfigReader.get("password")
            );

            token = service.login(request)
                    .as(LoginResponse.class)
                    .getTokens()
                    .getAccess()
                    .getToken();
        }
        return token;
    }
}
