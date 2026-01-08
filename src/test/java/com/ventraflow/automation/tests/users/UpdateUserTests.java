package com.ventraflow.automation.tests.users;

import com.ventraflow.automation.services.userservices.UserService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.UUID;

@Epic("User Module")
@Feature("Update User API")
public class UpdateUserTests {

    private final UserService userService = new UserService();
    private String userId; // update ke liye existing user
    private String token;

    private String uniqueEmail() {
        return "update" + UUID.randomUUID() + "@example.com";
    }

    private String uniqueName() {
        return "UpdatedUser-" + UUID.randomUUID();
    }

    /* ---------------- SETUP ---------------- */

    @BeforeMethod
    public void setupUser() {
        token = AuthUtil.getToken();

        Response response = userService.createUser(
                token,
                "InitialUser",
                uniqueEmail(),
                "Password123@",
                "readOnlyUser"
        );

        userId = response.jsonPath().getString("id");
        if (userId == null) {
            userId = response.jsonPath().getString("user.id");
        }

        Assert.assertNotNull(userId, "User creation failed, cannot run update tests");
    }

    /* ---------------- POSITIVE TESTS ---------------- */

    @Test(description = "Update user name and email successfully")
    @Severity(SeverityLevel.BLOCKER)
    public void updateUserNameAndEmail() {

        String updatedName = uniqueName();
        String updatedEmail = uniqueEmail();

        Response response = userService.updateUser(
                token,
                userId,
                updatedName,
                updatedEmail
        );

        Allure.addAttachment("Update User Response",
                "application/json",
                response.asPrettyString(),
                ".json");

        Assert.assertEquals(response.statusCode(), 200);

        Assert.assertEquals(response.jsonPath().getString("name"), updatedName);
        Assert.assertEquals(response.jsonPath().getString("email"), updatedEmail);
    }

    @Test(description = "Update user with only name")
    @Severity(SeverityLevel.CRITICAL)
    public void updateUserOnlyName() {

        String updatedName = uniqueName();

        Response response = userService.updateUser(
                token,
                userId,
                updatedName,
                null
        );

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("name"), updatedName);
    }

    @Test(description = "Update user with only email")
    @Severity(SeverityLevel.CRITICAL)
    public void updateUserOnlyEmail() {

        String updatedEmail = uniqueEmail();

        Response response = userService.updateUser(
                token,
                userId,
                null,
                updatedEmail
        );

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("email"), updatedEmail);
    }

    /* ---------------- NEGATIVE TESTS ---------------- */

    @Test(description = "Update user with invalid userId")
    @Severity(SeverityLevel.CRITICAL)
    public void updateUserInvalidUserId() {

        Response response = userService.updateUser(
                token,
                "invalidUserId",
                uniqueName(),
                uniqueEmail()
        );

        Assert.assertTrue(
                response.statusCode() == 400 || response.statusCode() == 404
        );
    }

    @Test(description = "Update user without token")
    @Severity(SeverityLevel.CRITICAL)
    public void updateUserWithoutToken() {

        Response response = userService.updateUser(
                "",
                userId,
                uniqueName(),
                uniqueEmail()
        );

        Assert.assertEquals(response.statusCode(), 401);
    }

    @Test(description = "Update user with invalid email format")
    @Severity(SeverityLevel.NORMAL)
    public void updateUserInvalidEmail() {

        Response response = userService.updateUser(
                token,
                userId,
                uniqueName(),
                "invalid-email"
        );

        Assert.assertEquals(response.statusCode(), 400);
        Assert.assertTrue(response.asString().contains("email"));
    }

    @Test(description = "Update user with empty request body")
    @Severity(SeverityLevel.NORMAL)
    public void updateUserEmptyBody() {

        Response response = userService.updateUser(
                token,
                userId,
                null,
                null
        );

        Assert.assertEquals(response.statusCode(), 400);
    }

    /* ---------------- CLEANUP ---------------- */

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        if (userId != null) {
            Response deleteResponse = userService.deleteUser(token, userId);

            Allure.addAttachment("Delete User Response",
                    "application/json",
                    deleteResponse.toString(),
                    ".json");
            userId = null;
        }
    }
}
