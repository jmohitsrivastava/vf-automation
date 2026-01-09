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
@Feature("Get Partner By ID API")
public class GetPartnerByIdTests {

    private PartnerService partnerService;
    private String token;

    @BeforeMethod
    public void setup() {
        partnerService = new PartnerService();
        token = AuthUtil.getToken();
        Assert.assertNotNull(token, "Token should not be null");
    }

    // 🔹 1. Get partner by valid dynamic ID - Happy Path
    @Test(description = "Get partner by dynamic ID - valid token")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid partner ID should return partner details")
    public void getPartnerByIdValidDynamic() {
        Allure.step("Fetching all partners to get a valid partner ID");
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            Allure.step("No partners found in DB. Skipping test.");
            return;
        }

        Object idObj = partners.get(0).get("id");
        if (idObj == null) {
            Allure.step("Partner ID is null. Skipping test.");
            return;
        }
        String partnerId = idObj.toString();
        Allure.step("Dynamic partnerId fetched: " + partnerId);

        Allure.step("Fetching partner by ID: " + partnerId);
        Response response = partnerService.getPartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        Allure.step("Verifying partner ID matches");
        Assert.assertEquals(response.jsonPath().getString("partner.id"), partnerId, "Partner ID should match");

        Allure.step("Verifying partner name exists");
        Assert.assertNotNull(response.jsonPath().getString("partner.name"), "Partner name should not be null");
    }

    // 🔹 2. Get partner with invalid token
    @Test(description = "Get partner by ID - invalid token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid token should return 401 Unauthorized")
    public void getPartnerByIdInvalidToken() {
        String partnerId = "695f6b1433ba82ed0dc6091c"; // Static ID for negative test

        Allure.step("Attempting to get partner with invalid token");
        Response response = partnerService.getPartner("invalid.token.here", partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 3. Get partner with empty token
    @Test(description = "Get partner with empty token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Empty token should return 401 Unauthorized")
    public void getPartnerWithEmptyToken() {
        String partnerId = "695f6b1433ba82ed0dc6091c";

        Allure.step("Attempting to get partner with empty token");
        Response response = partnerService.getPartner("", partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 4. Get partner with null token
    @Test(description = "Get partner with null token")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Null token should return 401 Unauthorized")
    public void getPartnerWithNullToken() {
        String partnerId = "695f6b1433ba82ed0dc6091c";

        Allure.step("Attempting to get partner with null token");
        Response response = partnerService.getPartner(null, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Status code should be 401 Unauthorized");
    }

    // 🔹 5. Get partner by non-existing ID (valid Mongo ID format)
    @Test(description = "Get partner by non-existing ID")
    @Severity(SeverityLevel.NORMAL)
    @Story("Non-existing partner ID should return 404 Not Found")
    public void getPartnerByIdNonExisting() {
        String nonExistingPartnerId = "507f1f77bcf86cd799439011"; // Valid Mongo ID format but doesn't exist

        Allure.step("Attempting to get non-existing partner");
        Response response = partnerService.getPartner(token, nonExistingPartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 404");
        Assert.assertEquals(response.statusCode(), 404, "Status code should be 404 Not Found");
    }

    // 🔹 6. Get partner by invalid ID format
    @Test(description = "Get partner by invalid ID format")
    @Severity(SeverityLevel.NORMAL)
    @Story("Invalid ID format should return appropriate error")
    public void getPartnerByIdInvalidFormat() {
        String invalidPartnerId = "invalid-id-123";

        Allure.step("Attempting to get partner with invalid ID format");
        Response response = partnerService.getPartner(token, invalidPartnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 400 or 404");
        Assert.assertTrue(response.statusCode() == 400 || response.statusCode() == 404,
                "Status code should be 400 Bad Request or 404 Not Found");
    }

    // 🔹 7. Validate partner response structure - Required fields
    @Test(description = "Validate partner response contains all required fields")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Partner response should contain all mandatory fields")
    public void validatePartnerResponseStructure() {
        Allure.step("Fetching all partners to get a valid partner ID");
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            Allure.step("No partners found in DB. Skipping test.");
            return;
        }

        Object idObj = partners.get(0).get("id");
        if (idObj == null) {
            Allure.step("Partner ID is null. Skipping test.");
            return;
        }
        String partnerId = idObj.toString();
        Response response = partnerService.getPartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate required fields in partner object
        String[] requiredFields = {"id", "name", "as2Id", "email", "status", "myCompany"};
        for (String field : requiredFields) {
            Allure.step("Validating field: " + field);
            Assert.assertNotNull(response.jsonPath().getString("partner." + field),
                    "Required field '" + field + "' should not be null");
        }
    }

    // 🔹 8. Validate certificate fields in partner response
    @Test(description = "Validate certificate fields (certificate_signin, certificate_encrytion) exist")
    @Severity(SeverityLevel.NORMAL)
    @Story("Partner response should contain certificate information")
    public void validatePartnerCertificateFields() {
        Allure.step("Fetching all partners to get a valid partner ID");
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            Allure.step("No partners found in DB. Skipping test.");
            return;
        }

        Object idObj = partners.get(0).get("id");
        if (idObj == null) {
            Allure.step("Partner ID is null. Skipping test.");
            return;
        }
        String partnerId = idObj.toString();
        Response response = partnerService.getPartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate certificate fields exist (they may be null but structure should exist)
        Allure.step("Validating certificate_signin structure");
        // Field exists in response (can be null or object) - structure validated
        Assert.assertNotNull(response.jsonPath().get("partner.certificate_signin"),
                "certificate_signin field should exist in response structure");

        Allure.step("Validating certificate_encrytion structure");
        // Field exists in response (can be null or object) - structure validated
        Assert.assertNotNull(response.jsonPath().get("partner.certificate_encrytion"),
                "certificate_encrytion field should exist in response structure");

        Allure.step("Certificate fields structure validated");
    }

    // 🔹 9. Validate partner status field
    @Test(description = "Validate partner status field has valid value")
    @Severity(SeverityLevel.NORMAL)
    @Story("Partner status should be one of: saved, registered, active, inactive")
    public void validatePartnerStatusField() {
        Allure.step("Fetching all partners to get a valid partner ID");
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            Allure.step("No partners found in DB. Skipping test.");
            return;
        }

        Object idObj = partners.get(0).get("id");
        if (idObj == null) {
            Allure.step("Partner ID is null. Skipping test.");
            return;
        }
        String partnerId = idObj.toString();
        Response response = partnerService.getPartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        String status = response.jsonPath().getString("partner.status");
        Allure.step("Partner status: " + status);

        Assert.assertNotNull(status, "Status field should not be null");
        Assert.assertFalse(status.isEmpty(), "Status field should not be empty");

        // Valid status values: saved, registered, active, inactive
        String[] validStatuses = {"saved", "registered", "active", "inactive"};
        boolean isValidStatus = false;
        for (String validStatus : validStatuses) {
            if (validStatus.equalsIgnoreCase(status)) {
                isValidStatus = true;
                break;
            }
        }

        Assert.assertTrue(isValidStatus, "Status should be one of: saved, registered, active, inactive. Actual: " + status);
    }

    // 🔹 10. Validate partner timestamps and metadata fields
    @Test(description = "Validate partner timestamps (createdAt, updatedAt) and metadata fields")
    @Severity(SeverityLevel.NORMAL)
    @Story("Partner response should contain timestamp and metadata information")
    public void validatePartnerTimestampsAndMetadata() {
        Allure.step("Fetching all partners to get a valid partner ID");
        Response allPartnersResponse = partnerService.getAllPartners(token);
        List<Map<String, Object>> partners = allPartnersResponse.jsonPath().getList("results");

        if (partners.isEmpty()) {
            Allure.step("No partners found in DB. Skipping test.");
            return;
        }

        Object idObj = partners.get(0).get("id");
        if (idObj == null) {
            Allure.step("Partner ID is null. Skipping test.");
            return;
        }
        String partnerId = idObj.toString();
        Response response = partnerService.getPartner(token, partnerId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate timestamps
        Allure.step("Validating createdAt field");
        String createdAt = response.jsonPath().getString("partner.createdAt");
        Assert.assertNotNull(createdAt, "createdAt field should not be null");
        Assert.assertFalse(createdAt.isEmpty(), "createdAt field should not be empty");

        Allure.step("Validating updatedAt field");
        String updatedAt = response.jsonPath().getString("partner.updatedAt");
        Assert.assertNotNull(updatedAt, "updatedAt field should not be null");
        Assert.assertFalse(updatedAt.isEmpty(), "updatedAt field should not be empty");

        // Validate metadata fields
        Allure.step("Validating createdBy field");
        String createdBy = response.jsonPath().getString("partner.createdBy");
        Assert.assertNotNull(createdBy, "createdBy field should not be null");

        Allure.step("Validating updatedBy field");
        String updatedBy = response.jsonPath().getString("partner.updatedBy");
        Assert.assertNotNull(updatedBy, "updatedBy field should not be null");

        // Validate AS2 identifiers
        Allure.step("Validating isaIdentifier array");
        List<String> isaIdentifier = response.jsonPath().getList("partner.isaIdentifier");
        Assert.assertNotNull(isaIdentifier, "isaIdentifier should not be null");

        Allure.step("Validating gsIdentifier array");
        List<String> gsIdentifier = response.jsonPath().getList("partner.gsIdentifier");
        Assert.assertNotNull(gsIdentifier, "gsIdentifier should not be null");
    }

}
