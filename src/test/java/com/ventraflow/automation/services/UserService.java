package com.ventraflow.automation.services;

import com.ventraflow.automation.base.BaseService;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserService extends BaseService {

    private final String usersEndpoint = "/v1/users";

    public Response getUserById(String token, String userId) {
        return requestWithAuth("/v1/users/" + userId, token, null, "GET");
    }

    // =================== Create User ===================
    public Response createUser(String token, String name, String email, String password, String role) {
        Map<String, Object> body = new HashMap<>();
        if (name != null) body.put("name", name);
        if (email != null) body.put("email", email);
        if (password != null) body.put("password", password);
        if (role != null) body.put("role", role);

        return requestWithAuth(usersEndpoint, token, body, "POST");
    }

    // =================== Delete User ===================
    public Response deleteUser(String token, String userId) {
        String endpoint = usersEndpoint + "/" + userId;
        return requestWithAuth(endpoint, token, null, "DELETE");
    }
    private Response requestWithAuth(String endpoint, String token, Object body, String method) {
        var req = given()
                .relaxedHTTPSValidation()
                .baseUri("https://dev-portal-api.infinitybeyonds.com")
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .log().all();

        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
            req.body(body); // only set body for POST/PUT/PATCH
        }

        switch (method.toUpperCase()) {
            case "GET":
                return req.get(endpoint).then().log().all().extract().response();
            case "POST":
                return req.post(endpoint).then().log().all().extract().response();
            case "PUT":
                return req.put(endpoint).then().log().all().extract().response();
            case "PATCH":  // Add PATCH support
                return req.patch(endpoint).then().log().all().extract().response();
            case "DELETE":
                return req.delete(endpoint).then().log().all().extract().response();
            default:
                throw new IllegalArgumentException("Unsupported method: " + method);
        }
    }

    public Response getUsers(String token, int page, int limit) {
        return given()
                .relaxedHTTPSValidation()
                .baseUri(com.ventraflow.automation.utils.ConfigReader.get("base.url"))
                .header("Authorization", "Bearer " + token)
                .queryParam("page", page)
                .queryParam("limit", limit)
                .log().all()
                .when()
                .get(usersEndpoint)
                .then()
                .log().all()
                .extract()
                .response();
    }


    public Response updateUser(String token, String userId, String name, String email) {
        Map<String, Object> body = new HashMap<>();

        if (name != null) body.put("name", name);
        if (email != null) body.put("email", email);

        // Use the existing requestWithAuth method
        return requestWithAuth("/v1/users/" + userId, token, body, "PATCH");  // Note: PATCH
    }



}
