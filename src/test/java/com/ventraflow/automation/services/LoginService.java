package com.ventraflow.automation.services;

import com.ventraflow.automation.base.BaseService;
import com.ventraflow.automation.models.LoginRequest;
import io.restassured.response.Response;

public class LoginService extends BaseService {

    private final String loginEndpoint = "/v1/auth/login"; // add leading slash;

    public Response login(LoginRequest request) {
        return post(loginEndpoint, request);
    }
}
