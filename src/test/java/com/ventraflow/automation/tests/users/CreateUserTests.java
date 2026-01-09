package com.ventraflow.automation.tests.users;

import com.ventraflow.automation.services.userservices.UserService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.UUID;

@Epic("User Module")
@Feature("Create User API")
public class CreateUserTests {

    private final UserService userService = new UserService();
    private String createdUserId; // cleanup ke liye

    private String uniqueEmail() {
        return "test" + UUID.randomUUID() + "@example.com";
    }

    private String uniqueName() {
        return "TestUser-" + UUID.randomUUID();
    }

    /* ---------------- POSITIVE TEST ---------------- */

    @Test(description = "Create user successfully and verify fields")
    @Severity(SeverityLevel.BLOCKER)
    public void createUserVerifyFields() {

        String token = AuthUtil.getToken();
        String name = uniqueName();
        String email = uniqueEmail();
        String password = "Password123@";

        Response response = userService.createUser(
                token,
                name,
                email,
                password,
                "readOnlyUser"
        );

        Allure.addAttachment("Create User Response",
                "application/json",
                response.asPrettyString(),
                ".json");

        Assert.assertEquals(response.statusCode(), 201);

        // 🔥 SAFE JSON READ
        String nameFromResponse = response.jsonPath().getString("name");
        if (nameFromResponse == null) {
            nameFromResponse = response.jsonPath().getString("user.name");
        }

        String emailFromResponse = response.jsonPath().getString("email");
        if (emailFromResponse == null) {
            emailFromResponse = response.jsonPath().getString("user.email");
        }

        createdUserId = response.jsonPath().getString("id");
        if (createdUserId == null) {
            createdUserId = response.jsonPath().getString("user.id");
        }

        Assert.assertEquals(nameFromResponse, name);
        Assert.assertEquals(emailFromResponse, email);
        Assert.assertNotNull(createdUserId);
    }

    /* ---------------- NEGATIVE TESTS ---------------- */

    @Test(description = "Create user with duplicate email")
    @Severity(SeverityLevel.CRITICAL)
    public void createUserDuplicateEmail() {

        String token = AuthUtil.getToken();
        String email = uniqueEmail();

        userService.createUser(token, uniqueName(), email, "Password123@", "readOnlyUser");

        Response response = userService.createUser(
                token,
                uniqueName(),
                email,
                "Password123@",
                "readOnlyUser"
        );

        Allure.addAttachment("Duplicate Email Response",
                "application/json",
                response.asPrettyString(),
                ".json");

        Assert.assertEquals(response.statusCode(), 400);
        Assert.assertTrue(response.asString().contains("Email already taken"));
    }

    @Test(description = "Create user without token")
    @Severity(SeverityLevel.CRITICAL)
    public void createUserWithoutToken() {

        Response response = userService.createUser(
                "",
                uniqueName(),
                uniqueEmail(),
                "Password123@",
                "readOnlyUser"
        );

        Assert.assertEquals(response.statusCode(), 401);
    }

    @Test(description = "Create user with invalid email")
    @Severity(SeverityLevel.NORMAL)
    public void createUserInvalidEmail() {

        String token = AuthUtil.getToken();

        Response response = userService.createUser(
                token,
                uniqueName(),
                "invalid-email",
                "Password123@",
                "readOnlyUser"
        );

        Assert.assertEquals(response.statusCode(), 400);
        Assert.assertTrue(response.asString().contains("valid email"));
    }

    @Test(description = "Create user without role")
    @Severity(SeverityLevel.NORMAL)
    public void createUserWithoutRole() {

        String token = AuthUtil.getToken();

        Response response = userService.createUser(
                token,
                uniqueName(),
                uniqueEmail(),
                "Password123@",
                null   // 👈 role missing simulate
        );


        Assert.assertEquals(response.statusCode(), 400);
    }

    /* ---------------- CLEANUP ---------------- */

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        if (createdUserId != null) {
            String token = AuthUtil.getToken();
            Response deleteResponse = userService.deleteUser(token, createdUserId);

            Allure.addAttachment("Delete User Response",
                    "application/json",
                    deleteResponse.toString(),
                    ".json");

            createdUserId = null;
        }
    }
}
