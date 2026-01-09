package com.ventraflow.automation.services.userservices;

import com.ventraflow.automation.base.BaseService;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserService extends BaseService {

    private final String usersEndpoint = "/v1/users";

    public Response getUserById(String token, String userId) {
        return requestWithAuth(usersEndpoint + "/" + userId, token, null, "GET");
    }

    public Response createUser(String token, String name, String email, String password, String role) {
        Map<String, Object> body = new HashMap<>();
        if (name != null) body.put("name", name);
        if (email != null) body.put("email", email);
        if (password != null) body.put("password", password);
        if (role != null) body.put("role", role);

        return requestWithAuth(usersEndpoint, token, body, "POST");
    }

    public Response updateUser(String token, String userId, String name, String email) {
        Map<String, Object> body = new HashMap<>();
        if (name != null) body.put("name", name);
        if (email != null) body.put("email", email);

        return requestWithAuth(usersEndpoint + "/" + userId, token, body, "PATCH");
    }

    // =================== Delete User ===================
    // Delete user directly returns Response
    public Response deleteUser(String token, String userId) {
        String endpoint = usersEndpoint + "/" + userId;
        return requestWithAuth(endpoint, token, null, "DELETE");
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

    // ===================== REQUEST WRAPPER =====================
    private Response requestWithAuth(String endpoint, String token, Object body, String method) {
        var req = given()
                .relaxedHTTPSValidation()
                .baseUri(com.ventraflow.automation.utils.ConfigReader.get("base.url"))
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .log().all();

        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method)) {
            req.body(body);
        }

        switch (method.toUpperCase()) {
            case "GET": return req.get(endpoint).then().log().all().extract().response();
            case "POST": return req.post(endpoint).then().log().all().extract().response();
            case "PUT": return req.put(endpoint).then().log().all().extract().response();
            case "PATCH": return req.patch(endpoint).then().log().all().extract().response();
            case "DELETE": return req.delete(endpoint).then().log().all().extract().response();
            default: throw new IllegalArgumentException("Unsupported method: " + method);
        }
    }
}
