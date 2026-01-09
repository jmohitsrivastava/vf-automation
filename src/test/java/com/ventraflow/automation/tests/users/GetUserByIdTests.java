package com.ventraflow.automation.tests.users;

import com.ventraflow.automation.services.userservices.UserService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

@Epic("User Module")
@Feature("Get User By ID API")
public class GetUserByIdTests {

    private final UserService userService = new UserService();

    // 🔹 1. Valid dynamic user ID
    @Test(description = "Get user by dynamic ID - valid token")
    @Severity(SeverityLevel.BLOCKER)
    public void getUserByIdValidDynamic() {
        String token = AuthUtil.getToken();

        Response allUsersResponse = userService.getUsers(token, 1, 10); // get first 10 users
        List<Map<String, Object>> users = allUsersResponse.jsonPath().getList("results");

        if (users.isEmpty()) {
            Allure.step("No users found in DB. Skipping test.");
            return;
        }

        String userId = users.get(0).get("id").toString();
        Allure.step("Dynamic userId fetched: " + userId);

        Response response = userService.getUserById(token, userId);
        Allure.addAttachment("Response Body", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("id"), userId);
        Assert.assertNotNull(response.jsonPath().getString("email"));
    }

    // 🔹 2. Invalid token
    @Test(description = "Get user by ID - invalid token")
    @Severity(SeverityLevel.CRITICAL)
    public void getUserByIdInvalidToken() {
        String userId = "anyid123"; // static for negative test

        Response response = userService.getUserById("invalid.token", userId);
        Allure.addAttachment("Response Body", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 401);
    }

    // 🔹 3. Non-existing ID (valid Mongo ID format)
    @Test(description = "Get user by non-existing ID")
    @Severity(SeverityLevel.NORMAL)
    public void getUserByIdNonExisting() {
        String token = AuthUtil.getToken();
        String nonExistingUserId = "507f1f77bcf86cd799439011"; // valid Mongo ID

        Response response = userService.getUserById(token, nonExistingUserId);
        Allure.addAttachment("Response Body", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 404);
    }

    // 🔹 4. Get user with empty token
    @Test(description = "Get user with empty token")
    @Severity(SeverityLevel.CRITICAL)
    public void getUserWithEmptyToken() {
        String userId = "507f1f77bcf86cd799439011";

        Response response = userService.getUserById("", userId);
        Allure.addAttachment("Response Body", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 401);
    }

    // 🔹 5. Get user with null token
    @Test(description = "Get user with null token")
    @Severity(SeverityLevel.CRITICAL)
    public void getUserWithNullToken() {
        String userId = "507f1f77bcf86cd799439011";

        Response response = userService.getUserById(null, userId);
        Allure.addAttachment("Response Body", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 401);
    }

    // 🔹 6. Get user by dynamic ID - check email exists
    @Test(description = "Check email field exists for valid user")
    @Severity(SeverityLevel.NORMAL)
    public void getUserEmailFieldCheck() {
        String token = AuthUtil.getToken();

        Response allUsersResponse = userService.getUsers(token, 1, 10);
        List<Map<String, Object>> users = allUsersResponse.jsonPath().getList("results");
        if (users.isEmpty()) return;

        String userId = users.get(0).get("id").toString();
        Response response = userService.getUserById(token, userId);

        Assert.assertNotNull(response.jsonPath().getString("email"), "Email field should not be null");
    }

    // 🔹 7. Get user by dynamic ID - check role exists
    @Test(description = "Check role field exists for valid user")
    @Severity(SeverityLevel.NORMAL)
    public void getUserRoleFieldCheck() {
        String token = AuthUtil.getToken();

        Response allUsersResponse = userService.getUsers(token, 1, 10);
        List<Map<String, Object>> users = allUsersResponse.jsonPath().getList("results");
        if (users.isEmpty()) return;

        String userId = users.get(0).get("id").toString();
        Response response = userService.getUserById(token, userId);

        Assert.assertNotNull(response.jsonPath().getString("role"), "Role field should not be null");
    }

    // 🔹 8. Get user - check isActive field
    @Test(description = "Check isActive field for valid user")
    @Severity(SeverityLevel.NORMAL)
    public void getUserIsActiveFieldCheck() {
        String token = AuthUtil.getToken();

        Response allUsersResponse = userService.getUsers(token, 1, 10);
        List<Map<String, Object>> users = allUsersResponse.jsonPath().getList("results");
        if (users.isEmpty()) return;

        String userId = users.get(0).get("id").toString();
        Response response = userService.getUserById(token, userId);

        Assert.assertTrue(response.jsonPath().getBoolean("isActive"), "User should be active");
    }

    // 🔹 9. Get multiple users and check count
    @Test(description = "Get multiple users and verify count")
    @Severity(SeverityLevel.NORMAL)
    public void getMultipleUsersCountCheck() {
        String token = AuthUtil.getToken();

        Response response = userService.getUsers(token, 1, 5);
        List<Map<String, Object>> users = response.jsonPath().getList("results");

        Assert.assertTrue(users.size() <= 5, "Number of users should be <= 5");
    }

    // 🔹 10. Get user by dynamic ID - check createdAt field
    @Test(description = "Check createdAt field for valid user")
    @Severity(SeverityLevel.NORMAL)
    public void getUserCreatedAtFieldCheck() {
        String token = AuthUtil.getToken();

        Response allUsersResponse = userService.getUsers(token, 1, 10);
        List<Map<String, Object>> users = allUsersResponse.jsonPath().getList("results");
        if (users.isEmpty()) return;

        String userId = users.get(0).get("id").toString();
        Response response = userService.getUserById(token, userId);

        Assert.assertNotNull(response.jsonPath().getString("createdAt"), "createdAt field should not be null");
    }
}
