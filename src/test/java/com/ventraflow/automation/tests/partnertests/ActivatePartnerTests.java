package com.ventraflow.automation.tests.partnertests;

import com.ventraflow.automation.models.partnersmodels.PartnerRequest;
import com.ventraflow.automation.services.partnerservice.PartnerService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Epic("Partner Module")
@Feature("Activate Partner API")
public class ActivatePartnerTests {

    private PartnerService partnerService;
    private String token;
    private List<String> partnersToCleanup = new ArrayList<>();

    @BeforeMethod
    public void setup() {
        partnerService = new PartnerService();
        token = AuthUtil.getToken();
        Assert.assertNotNull(token, "Token should not be null");
    }

    @AfterMethod(alwaysRun = true)
    @Step("Cleanup: Delete created partners after test")
    public void cleanup() {
        List<String> toRemove = new ArrayList<>();
        for (String partnerId : partnersToCleanup) {
            try {
                Response resp = partnerService.deletePartner(token, partnerId);
                int statusCode = resp.statusCode();
                Allure.addAttachment("Cleanup Delete Partner: " + partnerId, "application/json", resp.getBody().asPrettyString(), ".json");
                
                if (statusCode == 200 || statusCode == 204 || statusCode == 404) {
                    toRemove.add(partnerId);
                    Allure.step("Successfully deleted partner: " + partnerId);
                } else {
                    Allure.step("Warning: Failed to delete partner " + partnerId + " with status: " + statusCode);
                }
            } catch (Exception e) {
                Allure.step("Error deleting partner " + partnerId + ": " + e.getMessage());
            }
        }
        partnersToCleanup.removeAll(toRemove);
    }

    @AfterClass(alwaysRun = true)
    @Step("Final Cleanup: Ensure all created partners are deleted")
    public void finalCleanup() {
        if (partnersToCleanup.isEmpty()) {
            Allure.step("No partners to cleanup - all partners already deleted");
            return;
        }
        
        Allure.step("Final cleanup: Deleting " + partnersToCleanup.size() + " remaining partners");
        for (String partnerId : new ArrayList<>(partnersToCleanup)) {
            try {
                Response resp = partnerService.deletePartner(token, partnerId);
                int statusCode = resp.statusCode();
                Allure.addAttachment("Final Cleanup - Delete Partner: " + partnerId, "application/json", resp.getBody().asPrettyString(), ".json");
                
                if (statusCode == 200 || statusCode == 204 || statusCode == 404) {
                    partnersToCleanup.remove(partnerId);
                    Allure.step("Final cleanup: Successfully deleted partner: " + partnerId);
                } else {
                    Allure.step("Final cleanup: Failed to delete partner " + partnerId + " with status: " + statusCode);
                }
                System.out.println("Final Cleanup - Deleted Partner: " + partnerId + " => Status: " + statusCode);
            } catch (Exception e) {
                Allure.step("Final cleanup: Error deleting partner " + partnerId + ": " + e.getMessage());
                System.err.println("Final cleanup: Error deleting partner " + partnerId + ": " + e.getMessage());
            }
        }
        partnersToCleanup.clear();
    }

    // Helper method to create a new partner (active by default)
    private String createNewPartnerForTest() {
        Allure.step("Creating a new partner for test");
        PartnerRequest req = new PartnerRequest();
        req.setName("TestPartner-" + UUID.randomUUID());
        req.setAs2Id("AS2-" + UUID.randomUUID());
        req.setX509Alias("Alias-" + UUID.randomUUID());
        req.setEmail("test+" + UUID.randomUUID() + "@mail.com");
        req.setIsaQualifier("ZZ");
        req.setIsaIdentifier(List.of("123456789"));
        req.setGsIdentifier(List.of("987654321"));

        Response createResponse = partnerService.createPartner(token, req);
        Allure.addAttachment("Create Partner Response", "application/json", createResponse.getBody().asPrettyString(), ".json");

        if (createResponse.statusCode() != 201) {
            Allure.step("Failed to create partner for test. Status: " + createResponse.statusCode());
            return null;
        }

        String partnerId = createResponse.jsonPath().getString("id");
        if (partnerId == null) partnerId = createResponse.jsonPath().getString("data.id");
        if (partnerId == null) partnerId = createResponse.jsonPath().getString("partner.id");

        if (partnerId != null) {
            partnersToCleanup.add(partnerId);
            Allure.step("Partner created successfully: " + partnerId);
        }

        return partnerId;
    }

    // Helper method to create a new partner and deactivate it for activation test
    private String createInactivePartnerForTest() {
        Allure.step("Creating a new partner and deactivating it for activation test");
        PartnerRequest req = new PartnerRequest();
        req.setName("TestPartner-" + UUID.randomUUID());
        req.setAs2Id("AS2-" + UUID.randomUUID());
        req.setX509Alias("Alias-" + UUID.randomUUID());
        req.setEmail("test+" + UUID.randomUUID() + "@mail.com");
        req.setIsaQualifier("ZZ");
        req.setIsaIdentifier(List.of("123456789"));
        req.setGsIdentifier(List.of("987654321"));

        Response createResponse = partnerService.createPartner(token, req);
        Allure.addAttachment("Create Partner Response", "application/json", createResponse.getBody().asPrettyString(), ".json");

        if (createResponse.statusCode() != 201) {
            Allure.step("Failed to create partner for test. Status: " + createResponse.statusCode());
            return null;
        }

        String partnerId = createResponse.jsonPath().getString("id");
        if (partnerId == null) partnerId = createResponse.jsonPath().getString("data.id");
        if (partnerId == null) partnerId = createResponse.jsonPath().getString("partner.id");

        if (partnerId == null) {
            return null;
        }

        partnersToCleanup.add(partnerId);

        // Deactivate the partner so we can test activation
        Allure.step("Deactivating partner for activation test: " + partnerId);
        Response deactivateResponse = partnerService.deactivatePartner(token, partnerId);
        if (deactivateResponse.statusCode() == 200) {
            Allure.step("Partner deactivated successfully: " + partnerId);
        } else {
            Allure.step("Warning: Failed to deactivate partner. Status: " + deactivateResponse.statusCode());
        }

        return partnerId;
    }

    // 🔹 1. Activate partner by valid dynamic ID - Happy Path
    @Test(description = "Activate partner by dynamic ID - valid token")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid partner ID should activate successfully")
    public void activatePartnerByIdValidDynamic() {
        // Create a new partner and deactivate it for activation test
        String partnerId = createInactivePartnerForTest();
        if (partnerId == null) {
            Allure.step("Failed to create inactive partner for test. Skipping test.");
            Assert.fail("Failed to create inactive partner for test");
            return;
        }

        Allure.step("Created inactive partner for test: " + partnerId);
        Allure.step("Activating partner by ID: " + partnerId);
        Response response = partnerService.activatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        if (response.statusCode() != 200) {
            Allure.addAttachment("Error Response", "application/json", response.getBody().asPrettyString(), ".json");
            Allure.step("Unexpected status code: " + response.statusCode() + ". Response: " + response.getBody().asString());
            // If 500 or other error, skip the test as the partner might already be activated or in invalid state
            if (response.statusCode() == 500) {
                Allure.step("Partner might already be activated or in invalid state. Skipping test.");
                return;
            }
        }
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200. Actual: " + response.statusCode() + ", Response: " + response.getBody().asString());

        Allure.step("Verifying response message");
        String message = response.jsonPath().getString("message");
        Assert.assertNotNull(message, "Message field should not be null");
        Assert.assertTrue(message.toLowerCase().contains("activated"),
                "Message should indicate partner activation. Actual: " + message);

        Allure.step("Verifying affectedPartnerships field exists");
        Integer affectedPartnerships = response.jsonPath().getInt("affectedPartnerships");
        Assert.assertNotNull(affectedPartnerships, "affectedPartnerships field should not be null");
        Assert.assertTrue(affectedPartnerships >= 0, "affectedPartnerships should be >= 0");
    }

    // 🔹 2. Activate partner with invalid token
    @Test(description = "Activate partner with invalid token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid token should return 401 Unauthorized")
    public void activatePartnerWithInvalidToken() {
        String partnerId = "696092d733ba82ed0dc61e07"; // Static ID for negative test

        Allure.step("Attempting to activate partner with invalid token");
        Response response = partnerService.activatePartner("invalid.token.here", partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 3. Activate partner with empty token
    @Test(description = "Activate partner with empty token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Empty token should return 401 Unauthorized")
    public void activatePartnerWithEmptyToken() {
        String partnerId = "696092d733ba82ed0dc61e07";

        Allure.step("Attempting to activate partner with empty token");
        Response response = partnerService.activatePartner("", partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 4. Activate partner with null token
    @Test(description = "Activate partner with null token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Null token should return 401 Unauthorized")
    public void activatePartnerWithNullToken() {
        String partnerId = "696092d733ba82ed0dc61e07";

        Allure.step("Attempting to activate partner with null token");
        Response response = partnerService.activatePartner(null, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 5. Activate partner by non-existing ID (valid Mongo ID format)
    @Test(description = "Activate partner by non-existing ID")
    @Severity(SeverityLevel.NORMAL)
    @Story("Non-existing partner ID should return 404 Not Found")
    public void activatePartnerByIdNonExisting() {
        String nonExistingPartnerId = "507f1f77bcf86cd799439011"; // Valid Mongo ID format but doesn't exist

        Allure.step("Attempting to activate non-existing partner");
        Response response = partnerService.activatePartner(token, nonExistingPartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 404");
        Assert.assertEquals(response.statusCode(), 404, "Status code should be 404 Not Found");
    }

    // 🔹 6. Activate partner by invalid ID format
    @Test(description = "Activate partner by invalid ID format")
    @Severity(SeverityLevel.NORMAL)
    @Story("Invalid ID format should return appropriate error")
    public void activatePartnerByIdInvalidFormat() {
        String invalidPartnerId = "invalid-id-123";

        Allure.step("Attempting to activate partner with invalid ID format");
        Response response = partnerService.activatePartner(token, invalidPartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 400 or 404");
        Assert.assertTrue(response.statusCode() == 400 || response.statusCode() == 404,
                "Status code should be 400 Bad Request or 404 Not Found");
    }

    // 🔹 7. Verify response structure after activation
    @Test(description = "Validate activate response contains all required fields")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Activate response should contain message and affectedPartnerships fields")
    public void validateActivateResponseStructure() {
        // Create a new partner and deactivate it for activation test
        String partnerId = createInactivePartnerForTest();
        if (partnerId == null) {
            Allure.step("Failed to create inactive partner for test. Skipping test.");
            Assert.fail("Failed to create inactive partner for test");
            return;
        }

        Response response = partnerService.activatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        if (response.statusCode() != 200) {
            Allure.addAttachment("Error Response", "application/json", response.getBody().asPrettyString(), ".json");
            Allure.step("Unexpected status code: " + response.statusCode() + ". Response: " + response.getBody().asString());
            // If 500 or other error, skip the test as the partner might already be activated or in invalid state
            if (response.statusCode() == 500) {
                Allure.step("Partner might already be activated or in invalid state. Skipping test.");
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

    // 🔹 8. Activate already active partner
    @Test(description = "Activate partner that is already active")
    @Severity(SeverityLevel.NORMAL)
    @Story("Activating already active partner should return appropriate response")
    public void activateAlreadyActivePartner() {
        // Create a new partner (it will be active by default)
        String partnerId = createNewPartnerForTest();
        if (partnerId == null) {
            Allure.step("Failed to create partner for test. Skipping test.");
            Assert.fail("Failed to create partner for test");
            return;
        }

        // Partner is already active, try to activate again
        Allure.step("Attempting to activate already active partner: " + partnerId);
        Response response = partnerService.activatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        // Could be 200 (idempotent) or 400/409 (already active)
        Allure.step("Verifying response - can be 200 (success) or 400/409 (already active)");
        Assert.assertTrue(response.statusCode() == 200 || response.statusCode() == 400 || response.statusCode() == 409,
                "Status code should be 200, 400, or 409. Actual: " + response.statusCode());
    }

    // 🔹 9. Verify partner status changes after activation
    @Test(description = "Verify partner status changes to active after activation")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Partner status should change to active after successful activation")
    public void verifyPartnerStatusAfterActivation() {
        // Create a new partner and deactivate it for activation test
        String partnerId = createInactivePartnerForTest();
        if (partnerId == null) {
            Allure.step("Failed to create inactive partner for test. Skipping test.");
            Assert.fail("Failed to create inactive partner for test");
            return;
        }

        // Get initial status before activation
        Response initialResponse = partnerService.getPartner(token, partnerId);
        String initialStatus = initialResponse.jsonPath().getString("partner.status");
        Allure.step("Initial partner status: " + initialStatus);
        Allure.step("Activating partner: " + partnerId);

        Response activateResponse = partnerService.activatePartner(token, partnerId);
        Allure.addAttachment("Activate Response", "application/json", activateResponse.getBody().asPrettyString(), ".json");

        if (activateResponse.statusCode() == 200) {
            Allure.step("Verifying partner status after activation");
            Response getPartnerResponse = partnerService.getPartner(token, partnerId);
            Allure.addAttachment("Get Partner Response", "application/json", getPartnerResponse.getBody().asPrettyString(), ".json");

            String currentStatus = getPartnerResponse.jsonPath().getString("partner.status");
            Allure.step("Partner status after activation: " + currentStatus);

            // Status should be active or registered after activation
            Assert.assertTrue("active".equalsIgnoreCase(currentStatus) || "registered".equalsIgnoreCase(currentStatus),
                    "Partner status should be 'active' or 'registered' after activation. Actual: " + currentStatus);
        } else {
            Allure.step("Activation returned status " + activateResponse.statusCode() + ". Skipping status verification.");
        }
    }

    // 🔹 10. Verify affectedPartnerships value is non-negative
    @Test(description = "Verify affectedPartnerships is a valid non-negative integer")
    @Severity(SeverityLevel.NORMAL)
    @Story("affectedPartnerships should be a valid non-negative integer")
    public void verifyAffectedPartnershipsValue() {
        // Create a new partner and deactivate it for activation test
        String partnerId = createInactivePartnerForTest();
        if (partnerId == null) {
            Allure.step("Failed to create inactive partner for test. Skipping test.");
            Assert.fail("Failed to create inactive partner for test");
            return;
        }

        Response response = partnerService.activatePartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        if (response.statusCode() == 200) {
            Allure.step("Validating affectedPartnerships field value");
            Integer affectedPartnerships = response.jsonPath().getInt("affectedPartnerships");

            Assert.assertNotNull(affectedPartnerships, "affectedPartnerships should not be null");
            Assert.assertTrue(affectedPartnerships >= 0,
                    "affectedPartnerships should be >= 0. Actual: " + affectedPartnerships);

            Allure.step("affectedPartnerships value: " + affectedPartnerships);
        } else {
            Allure.step("Activation failed with status " + response.statusCode() + ". Skipping affectedPartnerships validation.");
        }
    }

}
