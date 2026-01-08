package com.ventraflow.automation.tests.users;

import com.ventraflow.automation.models.usersmodels.UsersResponse;
import com.ventraflow.automation.services.userservices.UserService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("User Module")
@Feature("Users API")
public class UserTests {

    private final UserService userService = new UserService();

    @Test(description = "Get users list - valid token")
    @Severity(SeverityLevel.BLOCKER)
    public void getUsersValid() {
        Allure.step("Fetching users list with valid token");
        Response response = userService.getUsers(AuthUtil.getToken(), 1, 10);

        Allure.step("Attaching response for Allure report");
        Allure.addAttachment("Users List Response", "application/json", response.getBody().asString(), ".json");

        Allure.step("Asserting status code is 200");
        Assert.assertEquals(response.statusCode(), 200);
    }

    @Test(description = "Unauthorized access without token")
    @Severity(SeverityLevel.CRITICAL)
    public void getUsersWithoutToken() {
        Allure.step("Fetching users list without token");
        Response response = userService.getUsers("", 1, 10);

        Allure.addAttachment("Response Without Token", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 401, "Status should be 401 UNAUTHORIZED");
    }

    @Test(description = "Invalid token access")
    @Severity(SeverityLevel.CRITICAL)
    public void getUsersInvalidToken() {
        Allure.step("Fetching users list with invalid token");
        Response response = userService.getUsers("invalid.token", 1, 10);

        Allure.addAttachment("Response Invalid Token", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 401, "Status should be 401 UNAUTHORIZED");
    }

    @Test(description = "Pagination - page beyond limit")
    @Severity(SeverityLevel.NORMAL)
    public void getUsersLargePage() {
        Allure.step("Fetching users list for a page beyond limit");
        Response response = userService.getUsers(AuthUtil.getToken(), 999, 10);

        UsersResponse body = response.as(UsersResponse.class);

        Allure.addAttachment("Response Large Page", "application/json", response.getBody().asString(), ".json");

        Assert.assertTrue(body.getResults().isEmpty(), "Results should be empty for out-of-range page");
    }

    @Test(description = "Negative page value")
    @Severity(SeverityLevel.MINOR)
    public void getUsersNegativePage() {
        Allure.step("Fetching users list for negative page value");
        Response response = userService.getUsers(AuthUtil.getToken(), -1, 10);

        Allure.addAttachment("Response Negative Page", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 200, "API should handle negative page gracefully");
    }

    @Test(description = "Limit zero")
    @Severity(SeverityLevel.MINOR)
    public void getUsersZeroLimit() {
        Allure.step("Fetching users list with limit 0");
        Response response = userService.getUsers(AuthUtil.getToken(), 1, 0);

        Allure.addAttachment("Response Zero Limit", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);
    }

    @Test(description = "Limit greater than allowed")
    @Severity(SeverityLevel.MINOR)
    public void getUsersHighLimit() {
        Allure.step("Fetching users list with high limit (1000)");
        Response response = userService.getUsers(AuthUtil.getToken(), 1, 1000);

        Allure.addAttachment("Response High Limit", "application/json", response.getBody().asString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);
    }

    @Test(description = "Verify response schema")
    @Severity(SeverityLevel.NORMAL)
    public void verifyUserFields() {
        Allure.step("Fetching users list to verify response fields");
        Response response = userService.getUsers(AuthUtil.getToken(), 1, 10);

        UsersResponse body = response.as(UsersResponse.class);

        Allure.addAttachment("Response Schema Check", "application/json", response.getBody().asString(), ".json");

        Assert.assertNotNull(body.getResults().get(0).getEmail(), "Email should not be null for any user");
    }

    @Test(description = "Performance sanity")
    @Severity(SeverityLevel.NORMAL)
    public void usersApiPerformance() {
        Allure.step("Measuring API response time for users list");
        Response response = userService.getUsers(AuthUtil.getToken(), 1, 10);

        Allure.addAttachment("Performance Response", "application/json", response.getBody().asString(), ".json");

        Allure.step("Asserting response time is less than 3000ms");
        Assert.assertTrue(response.time() < 3000, "Response time should be less than 3 seconds");
    }
}
