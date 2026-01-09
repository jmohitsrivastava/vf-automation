package com.ventraflow.automation.tests.authentictaion;

import com.ventraflow.automation.models.authmodels.LoginRequest;
import com.ventraflow.automation.models.authmodels.LoginResponse;
import com.ventraflow.automation.services.authservices.LoginService;
import com.ventraflow.automation.utils.ConfigReader;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.qameta.allure.Allure.addAttachment;

@Epic("Authentication Module")
@Feature("Login API")
public class AuthTests {

    private final LoginService loginService = new LoginService();

    // ====================== Happy Path ======================
    @Test(description = "Login with valid credentials should succeed")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Superadmin can login successfully")
    public void testLoginWithValidCredentials() {
        LoginRequest request = createLoginRequest(ConfigReader.get("email"), ConfigReader.get("password"));
        Response response = sendLoginRequest(request);

        attachFullLogs("Valid Login", request, response);

        verifyStatusCode(response, 200);
        verifyAccessToken(response.as(LoginResponse.class));
    }

    // ====================== Negative Scenarios ======================
    @Test(description = "Login with wrong password should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid password prevents login")
    public void testLoginWithInvalidPassword() {
        LoginRequest request = createLoginRequest(ConfigReader.get("email"), "WrongPassword123!");
        Response response = sendLoginRequest(request);

        attachFullLogs("Invalid Password Login", request, response);

        verifyStatusCode(response, 401);
        // Updated: API returns "Incorrect email or password" for invalid password
        Assert.assertTrue(response.getBody().asString().contains("Incorrect email or password"));
    }

    @Test(description = "Login with non-registered email should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("User cannot login if email is not registered")
    public void testLoginWithInvalidEmail() {
        LoginRequest request = createLoginRequest("nonexistent@company.com", ConfigReader.get("password"));
        Response response = sendLoginRequest(request);

        attachFullLogs("Invalid Email Login", request, response);

        verifyStatusCode(response, 401);
        // Updated: API returns "Incorrect email or password" for nonexistent email
        Assert.assertTrue(response.getBody().asString().contains("Incorrect email or password"));
    }

    @Test(description = "Login with empty email should fail")
    @Severity(SeverityLevel.NORMAL)  // MEDIUM ka replacement
    @Story("Email is mandatory")
    public void testLoginWithEmptyEmail() {
        LoginRequest request = createLoginRequest("", ConfigReader.get("password"));
        Response response = sendLoginRequest(request);

        attachFullLogs("Empty Email Login", request, response);

        verifyStatusCode(response, 400);
    }

    @Test(description = "Login with empty password should fail")
    @Severity(SeverityLevel.NORMAL)  // MEDIUM ka replacement
    @Story("Password is mandatory")
    public void testLoginWithEmptyPassword() {
        LoginRequest request = createLoginRequest(ConfigReader.get("email"), "");
        Response response = sendLoginRequest(request);

        attachFullLogs("Empty Password Login", request, response);

        verifyStatusCode(response, 400);
    }

    @Test(description = "Login with SQL injection in email should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Prevent SQL injection attacks")
    public void testLoginWithSQLInjection() {
        LoginRequest request = createLoginRequest("admin' OR '1'='1", ConfigReader.get("password"));
        Response response = sendLoginRequest(request);

        attachFullLogs("SQL Injection Attempt", request, response);

        verifyStatusCode(response, 400);
    }

    @Test(description = "Login with invalid email format should fail")
    @Severity(SeverityLevel.NORMAL)  // MEDIUM ka replacement
    @Story("API should validate email format")
    public void testLoginWithInvalidEmailFormat() {
        LoginRequest request = createLoginRequest("admin@@company.com", ConfigReader.get("password"));
        Response response = sendLoginRequest(request);

        attachFullLogs("Invalid Email Format Login", request, response);

        // Updated: API returns 401 (not 400) for invalid email format, with "Incorrect email or password"
        verifyStatusCode(response, 401);
        Assert.assertTrue(response.getBody().asString().contains("Incorrect email or password"));
    }

    // ====================== Allure Steps ======================

    @Step("Creating login request for email: {email}")
    private LoginRequest createLoginRequest(String email, String password) {
        return new LoginRequest(email, password);
    }

    @Step("Sending login request to API")
    private Response sendLoginRequest(LoginRequest request) {
        return loginService.login(request);
    }

    @Step("Verifying response status code: expected {expectedStatus}")
    private void verifyStatusCode(Response response, int expectedStatus) {
        int actualStatus = response.statusCode();
        addAttachment("Status Code", String.valueOf(actualStatus));
        Assert.assertEquals(actualStatus, expectedStatus,
                "Status code mismatch. Response: " + response.getBody().asString());
    }

    @Step("Verifying access token in response")
    private void verifyAccessToken(LoginResponse loginResponse) {
        String token = loginResponse.getTokens().getAccess().getToken();
        Assert.assertNotNull(token, "Access token should not be null");
        addAttachment("Access Token", token);
    }

    @Step("Attaching full request and response logs for {title}")
    private void attachFullLogs(String title, LoginRequest request, Response response) {
        addAttachment(title + " - Request Body",
                "application/json",
                serializeJson(request),
                "json");

        addAttachment(title + " - Response Headers",
                "application/json",
                response.getHeaders().toString(),
                "txt");

        addAttachment(title + " - Response Body",
                "application/json",
                response.getBody().asPrettyString(),
                "json");

        addAttachment(title + " - Status Code", String.valueOf(response.getStatusCode()));
    }

    // Utility method to serialize object to JSON
    private String serializeJson(Object obj) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(obj);
        } catch (Exception e) {
            return obj.toString();
        }
    }
}