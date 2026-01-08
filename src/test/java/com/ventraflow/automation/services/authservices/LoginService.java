package com.ventraflow.automation.services.authservices;

import com.ventraflow.automation.base.BaseService;
import com.ventraflow.automation.models.authmodels.LoginRequest;
import io.restassured.response.Response;

public class LoginService extends BaseService {

    private static final String LOGIN_ENDPOINT = "/v1/auth/login";

    public Response login(LoginRequest request) {
        return post(LOGIN_ENDPOINT, request);
    }
}
