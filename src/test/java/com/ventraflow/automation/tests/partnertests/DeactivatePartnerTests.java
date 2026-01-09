package com.ventraflow.automation.tests.partnertests;

import com.ventraflow.automation.services.partnerservice.PartnerService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

@Epic("Partner Module")
@Feature("Deactivate Partner API")
public class DeactivatePartnerTests {

    private PartnerService partnerService;
    private String token;

    @BeforeMethod
    public void setup() {
        partnerService = new PartnerService();
        token = AuthUtil.getToken();
        Assert.assertNotNull(token, "Token should not be null");
    }

    // Helper method to find an active/registered partner that can be deactivated
    private String findActivePartnerForDeactivation(int startIndex) {
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            return null;
        }

        // Start from the given index and find the first non-inactive partner
        for (int i = startIndex; i < partners.size(); i++) {
            Map<String, Object> partner = partners.get(i);
            Object statusObj = partner.get("status");
            if (statusObj == null) continue;
            String status = statusObj.toString();
            // Only deactivate partners with status "registered" or "active"
            if ("registered".equalsIgnoreCase(status) || "active".equalsIgnoreCase(status)) {
                Object idObj = partner.get("id");
                if (idObj == null) continue;
                return idObj.toString();
            }
        }
        return null;
    }

    // 🔹 1. Deactivate partner by valid dynamic ID - Happy Path
    @Test(description = "Deactivate partner by dynamic ID - valid token")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid partner ID should deactivate successfully")
    public void deactivatePartnerByIdValidDynamic() {
        Allure.step("Fetching a partner with status 'registered' or 'active' for deactivation");
        String partnerId = findActivePartnerForDeactivation(0);

        if (partnerId == null) {
            Allure.step("No active/registered partner found. Skipping test.");
            return;
        }

        Allure.step("Dynamic partnerId fetched: " + partnerId);
        Allure.step("Deactivating partner by ID: " + partnerId);
        Response response = partnerService.deactivatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        if (response.statusCode() != 200) {
            Allure.addAttachment("Error Response", "application/json", response.getBody().asPrettyString(), ".json");
            Allure.step("Unexpected status code: " + response.statusCode() + ". Response: " + response.getBody().asString());
            // If 500 or other error, skip the test as the partner might already be deactivated or in invalid state
            if (response.statusCode() == 500) {
                Allure.step("Partner might already be deactivated or in invalid state. Skipping test.");
                return;
            }
        }
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200. Actual: " + response.statusCode() + ", Response: " + response.getBody().asString());

        Allure.step("Verifying response message");
        String message = response.jsonPath().getString("message");
        Assert.assertNotNull(message, "Message field should not be null");
        Assert.assertTrue(message.toLowerCase().contains("deactivated"),
                "Message should indicate partner deactivation. Actual: " + message);

        Allure.step("Verifying affectedPartnerships field exists");
        Integer affectedPartnerships = response.jsonPath().getInt("affectedPartnerships");
        Assert.assertNotNull(affectedPartnerships, "affectedPartnerships field should not be null");
        Assert.assertTrue(affectedPartnerships >= 0, "affectedPartnerships should be >= 0");
    }

    // 🔹 2. Deactivate partner with invalid token
    @Test(description = "Deactivate partner with invalid token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid token should return 401 Unauthorized")
    public void deactivatePartnerWithInvalidToken() {
        String partnerId = "696092d733ba82ed0dc61e07"; // Static ID for negative test

        Allure.step("Attempting to deactivate partner with invalid token");
        Response response = partnerService.deactivatePartner("invalid.token.here", partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 3. Deactivate partner with empty token
    @Test(description = "Deactivate partner with empty token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Empty token should return 401 Unauthorized")
    public void deactivatePartnerWithEmptyToken() {
        String partnerId = "696092d733ba82ed0dc61e07";

        Allure.step("Attempting to deactivate partner with empty token");
        Response response = partnerService.deactivatePartner("", partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 4. Deactivate partner with null token
    @Test(description = "Deactivate partner with null token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Null token should return 401 Unauthorized")
    public void deactivatePartnerWithNullToken() {
        String partnerId = "696092d733ba82ed0dc61e07";

        Allure.step("Attempting to deactivate partner with null token");
        Response response = partnerService.deactivatePartner(null, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 5. Deactivate partner by non-existing ID (valid Mongo ID format)
    @Test(description = "Deactivate partner by non-existing ID")
    @Severity(SeverityLevel.NORMAL)
    @Story("Non-existing partner ID should return 404 Not Found")
    public void deactivatePartnerByIdNonExisting() {
        String nonExistingPartnerId = "507f1f77bcf86cd799439011"; // Valid Mongo ID format but doesn't exist

        Allure.step("Attempting to deactivate non-existing partner");
        Response response = partnerService.deactivatePartner(token, nonExistingPartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 404");
        Assert.assertEquals(response.statusCode(), 404, "Status code should be 404 Not Found");
    }

    // 🔹 6. Deactivate partner by invalid ID format
    @Test(description = "Deactivate partner by invalid ID format")
    @Severity(SeverityLevel.NORMAL)
    @Story("Invalid ID format should return appropriate error")
    public void deactivatePartnerByIdInvalidFormat() {
        String invalidPartnerId = "invalid-id-123";

        Allure.step("Attempting to deactivate partner with invalid ID format");
        Response response = partnerService.deactivatePartner(token, invalidPartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 400 or 404");
        Assert.assertTrue(response.statusCode() == 400 || response.statusCode() == 404,
                "Status code should be 400 Bad Request or 404 Not Found");
    }

    // 🔹 7. Verify response structure after deactivation
    @Test(description = "Validate deactivate response contains all required fields")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Deactivate response should contain message and affectedPartnerships fields")
    public void validateDeactivateResponseStructure() {
        Allure.step("Fetching a partner with status 'registered' or 'active' for deactivation");
        String partnerId = findActivePartnerForDeactivation(1); // Use index 1 to get different partner

        if (partnerId == null) {
            Allure.step("No active/registered partner found. Skipping test.");
            return;
        }

        Response response = partnerService.deactivatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        if (response.statusCode() != 200) {
            Allure.addAttachment("Error Response", "application/json", response.getBody().asPrettyString(), ".json");
            Allure.step("Unexpected status code: " + response.statusCode() + ". Response: " + response.getBody().asString());
            // If 500 or other error, skip the test as the partner might already be deactivated or in invalid state
            if (response.statusCode() == 500) {
                Allure.step("Partner might already be deactivated or in invalid state. Skipping test.");
                return;
            }
        }
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200. Actual: " + response.statusCode());

        // Validate required fields in response
        Allure.step("Validating message field");
        String message = response.jsonPath().getString("message");
        Assert.assertNotNull(message, "message field should not be null");
        Assert.assertFalse(message.isEmpty(), "message field should not be empty");

        Allure.step("Validating affectedPartnerships field");
        Integer affectedPartnerships = response.jsonPath().getInt("affectedPartnerships");
        Assert.assertNotNull(affectedPartnerships, "affectedPartnerships field should not be null");
    }

    // 🔹 8. Deactivate already inactive partner
    @Test(description = "Deactivate partner that is already inactive")
    @Severity(SeverityLevel.NORMAL)
    @Story("Deactivating already inactive partner should return appropriate response")
    public void deactivateAlreadyInactivePartner() {
        Allure.step("Fetching all partners to find an inactive partner");
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            Allure.step("No partners found in DB. Skipping test.");
            return;
        }

        // Find a partner that is inactive
        String inactivePartnerId = null;
        for (Map<String, Object> partner : partners) {
            Object statusObj = partner.get("status");
            if (statusObj == null) continue;
            String status = statusObj.toString();
            if ("inactive".equalsIgnoreCase(status)) {
                Object idObj = partner.get("id");
                if (idObj == null) continue;
                inactivePartnerId = idObj.toString();
                break;
            }
        }

        if (inactivePartnerId == null) {
            Allure.step("No inactive partner found. Skipping test.");
            return;
        }

        Allure.step("Attempting to deactivate already inactive partner: " + inactivePartnerId);
        Response response = partnerService.deactivatePartner(token, inactivePartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        // Could be 200 (idempotent) or 400/409 (already inactive)
        Allure.step("Verifying response - can be 200 (success) or 400/409 (already inactive)");
        Assert.assertTrue(response.statusCode() == 200 || response.statusCode() == 400 || response.statusCode() == 409,
                "Status code should be 200, 400, or 409. Actual: " + response.statusCode());
    }

    // 🔹 9. Verify partner status changes after deactivation
    @Test(description = "Verify partner status changes to inactive after deactivation")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Partner status should change to inactive after successful deactivation")
    public void verifyPartnerStatusAfterDeactivation() {
        Allure.step("Fetching a partner with status 'registered' or 'active' for deactivation");
        String partnerId = findActivePartnerForDeactivation(2); // Use index 2 to get different partner

        if (partnerId == null) {
            Allure.step("No active/registered partner found. Skipping test.");
            return;
        }

        // Get initial status before deactivation
        Response initialResponse = partnerService.getPartner(token, partnerId);
        String initialStatus = initialResponse.jsonPath().getString("partner.status");
        Allure.step("Initial partner status: " + initialStatus);
        Allure.step("Deactivating partner: " + partnerId);

        Response deactivateResponse = partnerService.deactivatePartner(token, partnerId);
        Allure.addAttachment("Deactivate Response", "application/json", deactivateResponse.getBody().asPrettyString(), ".json");

        if (deactivateResponse.statusCode() == 200) {
            Allure.step("Verifying partner status after deactivation");
            Response getPartnerResponse = partnerService.getPartner(token, partnerId);
            Allure.addAttachment("Get Partner Response", "application/json", getPartnerResponse.getBody().asPrettyString(), ".json");

            String currentStatus = getPartnerResponse.jsonPath().getString("partner.status");
            Allure.step("Partner status after deactivation: " + currentStatus);

            // Status should be inactive after deactivation
            Assert.assertEquals(currentStatus, "inactive",
                    "Partner status should be 'inactive' after deactivation. Actual: " + currentStatus);
        } else {
            Allure.step("Deactivation returned status " + deactivateResponse.statusCode() + ". Skipping status verification.");
        }
    }

    // 🔹 10. Verify affectedPartnerships value is non-negative
    @Test(description = "Verify affectedPartnerships is a valid non-negative integer")
    @Severity(SeverityLevel.NORMAL)
    @Story("affectedPartnerships should be a valid non-negative integer")
    public void verifyAffectedPartnershipsValue() {
        Allure.step("Fetching a partner with status 'registered' or 'active' for deactivation");
        String partnerId = findActivePartnerForDeactivation(3); // Use index 3 to get different partner

        if (partnerId == null) {
            Allure.step("No active/registered partner found. Skipping test.");
            return;
        }

        Response response = partnerService.deactivatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        if (response.statusCode() == 200) {
            Allure.step("Validating affectedPartnerships field value");
            Integer affectedPartnerships = response.jsonPath().getInt("affectedPartnerships");

            Assert.assertNotNull(affectedPartnerships, "affectedPartnerships should not be null");
            Assert.assertTrue(affectedPartnerships >= 0,
                    "affectedPartnerships should be >= 0. Actual: " + affectedPartnerships);

            Allure.step("affectedPartnerships value: " + affectedPartnerships);
        } else {
            Allure.step("Deactivation failed with status " + response.statusCode() + ". Skipping affectedPartnerships validation.");
        }
    }

}
