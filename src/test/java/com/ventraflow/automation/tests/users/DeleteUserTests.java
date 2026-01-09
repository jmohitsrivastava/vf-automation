package com.ventraflow.automation.tests.users;

import com.ventraflow.automation.models.usersmodels.UserRequest;
import com.ventraflow.automation.services.userservices.UserService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

import static io.qameta.allure.Allure.addAttachment;

@Epic("User Module")
@Feature("Delete User API")
public class DeleteUserTests {

    private UserService userService;
    private String userId;
    private String validToken;

    @BeforeMethod
    @Step("Setup before each test: create user and get token")
    public void setup() {
        userService = new UserService();

        // Token dynamically fetch kare using AuthUtil
        validToken = AuthUtil.getToken();
        Assert.assertNotNull(validToken, "Failed to get a valid token");
        addAttachment("Valid Token", validToken);

        // Naya user create kare dynamically har test ke liye
        String randomEmail = "delete" + UUID.randomUUID() + "@example.com";
        UserRequest newUser = new UserRequest();
        newUser.setName("DeleteUser-" + UUID.randomUUID());
        newUser.setEmail(randomEmail);
        newUser.setPassword("Password123@");
        newUser.setRole("readOnlyUser");

        addAttachment("Request Payload",
                "Name: " + newUser.getName() + "\n" +
                        "Email: " + newUser.getEmail() + "\n" +
                        "Role: " + newUser.getRole()
        );

        Response response = userService.createUser(
                validToken,
                newUser.getName(),
                newUser.getEmail(),
                newUser.getPassword(),
                newUser.getRole()
        );

        // Attach raw response to Allure
        addAttachment("Create User Response", response.asString());
        addAttachment("Status Code", String.valueOf(response.getStatusCode()));

        Assert.assertEquals(response.getStatusCode(), 201, "User creation failed");
        userId = response.jsonPath().getString("id");
        Assert.assertNotNull(userId, "User ID is null after creation");
    }

    @AfterMethod
    @Step("Cleanup after each test: delete user if exists")
    public void cleanup() {
        if (userId != null) {
            Response response = userService.deleteUser(validToken, userId);
            addAttachment("Cleanup Delete Response", response.asString());
            addAttachment("Cleanup Status Code", String.valueOf(response.getStatusCode()));
        }
    }

    @Test(description = "Delete user with valid token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("As a system admin, I want to delete a user with valid token")
    public void deleteUserValidToken() {
        Response response = userService.deleteUser(validToken, userId);

        addAttachment("Delete User Response", response.asString());
        addAttachment("Status Code", String.valueOf(response.getStatusCode()));

        // Check JSON or fallback to string contains
        if(response.getContentType().contains("application/json")) {
            String message = response.jsonPath().getString("message");
            Assert.assertEquals(message, "User deleted successfully");
        } else {
            Assert.assertTrue(response.asString().contains("User deleted successfully"));
        }

        userId = null; // user deleted
    }

    @Test(description = "Delete user with invalid token")
    @Severity(SeverityLevel.NORMAL)
    @Story("Deleting user with invalid token should fail")
    public void deleteUserInvalidToken() {
        Response response = userService.deleteUser("invalid.token", userId);

        addAttachment("Delete User Response", response.asString());
        addAttachment("Status Code", String.valueOf(response.getStatusCode()));

        if(response.getContentType().contains("application/json")) {
            String message = response.jsonPath().getString("message");
            Assert.assertEquals(message, "Please authenticate");
        } else {
            Assert.assertTrue(response.asString().contains("Please authenticate"));
        }
    }

    @Test(description = "Delete user with null token")
    @Severity(SeverityLevel.NORMAL)
    @Story("Deleting user with null token should fail")
    public void deleteUserNullToken() {
        Response response = userService.deleteUser(null, userId);

        addAttachment("Delete User Response", response.asString());
        addAttachment("Status Code", String.valueOf(response.getStatusCode()));

        if(response.getContentType().contains("application/json")) {
            String message = response.jsonPath().getString("message");
            Assert.assertEquals(message, "Please authenticate");
        } else {
            Assert.assertTrue(response.asString().contains("Please authenticate"));
        }
    }

    @Test(description = "Delete user with empty token")
    @Severity(SeverityLevel.NORMAL)
    @Story("Deleting user with empty token should fail")
    public void deleteUserEmptyToken() {
        Response response = userService.deleteUser("", userId);

        addAttachment("Delete User Response", response.asString());
        addAttachment("Status Code", String.valueOf(response.getStatusCode()));

        if(response.getContentType().contains("application/json")) {
            String message = response.jsonPath().getString("message");
            Assert.assertEquals(message, "Please authenticate");
        } else {
            Assert.assertTrue(response.asString().contains("Please authenticate"));
        }
    }
}
