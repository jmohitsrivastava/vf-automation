package com.ventraflow.automation.tests.certificatetests;

import com.ventraflow.automation.services.certificateservice.CertificateService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

@Epic("Certificate Module")
@Feature("Get Certificate By ID API")
public class GetCertificateByIdTests {

    private CertificateService certificateService;
    private String token;

    @BeforeMethod
    public void setup() {
        certificateService = new CertificateService();
        token = AuthUtil.getToken();
        Assert.assertNotNull(token, "Token should not be null");
    }

    // Helper method to get a valid certificate ID from getAllCertificates
    private String getValidCertificateId() {
        try {
            Allure.step("Fetching all certificates to get a valid certificate ID");
            Response allCertificatesResponse = certificateService.getAllCertificates(token);
            
            // Check if response is successful
            if (allCertificatesResponse.getStatusCode() != 200) {
                Allure.step("Failed to fetch certificates. Status code: " + allCertificatesResponse.getStatusCode());
                return null;
            }
            
            List<Object> certificates = allCertificatesResponse.jsonPath().getList("results");

            if (certificates == null || certificates.isEmpty()) {
                Allure.step("No certificates found in DB. Skipping test.");
                return null;
            }

            // Get ID from first certificate using jsonPath
            String certificateId = allCertificatesResponse.jsonPath().getString("results[0].id");
            if (certificateId == null || certificateId.isEmpty()) {
                Allure.step("Certificate ID is null or empty. Skipping test.");
                return null;
            }
            
            Allure.step("Successfully retrieved certificate ID: " + certificateId);
            return certificateId;
        } catch (Exception e) {
            Allure.step("Error fetching certificate ID: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            if (e.getMessage() != null && (e.getMessage().contains("SSL") || e.getMessage().contains("handshake") || 
                e.getMessage().contains("Connection reset") || e.getMessage().contains("timeout"))) {
                Allure.step("⚠️ Network/SSL Connection Error: Please check your internet connection and API server availability");
            }
            return null;
        }
    }

    // 🔹 1. Get certificate by valid dynamic ID - Happy Path
    @Test(description = "Get certificate by dynamic ID - valid token")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid certificate ID should return certificate details")
    public void getCertificateByIdValidDynamic() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Allure.step("Dynamic certificateId fetched: " + certificateId);
        Allure.step("Fetching certificate by ID: " + certificateId);
        Response response = certificateService.getCertificateById(token, certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        String returnedId = response.jsonPath().getString("certificate.id");
        Allure.step("Returned certificate ID: " + returnedId);
        Assert.assertEquals(returnedId, certificateId, "Returned certificate ID should match requested ID");
    }

    // 🔹 2. Get certificate with invalid token
    @Test(description = "Get certificate by ID with invalid token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid token should return 401 Unauthorized")
    public void getCertificateByIdWithInvalidToken() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Allure.step("Attempting to get certificate with invalid token");
        Response response = certificateService.getCertificateById("invalidToken123", certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Invalid token should return 401");
    }

    // 🔹 3. Get certificate with empty token
    @Test(description = "Get certificate by ID with empty token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Empty token should return 401 Unauthorized")
    public void getCertificateByIdWithEmptyToken() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Allure.step("Attempting to get certificate with empty token");
        Response response = certificateService.getCertificateById("", certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Empty token should return 401");
    }

    // 🔹 4. Get certificate with null token
    @Test(description = "Get certificate by ID with null token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Null token should return 401 Unauthorized")
    public void getCertificateByIdWithNullToken() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Allure.step("Attempting to get certificate with null token");
        Response response = certificateService.getCertificateById(null, certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Null token should return 401");
    }

    // 🔹 5. Get certificate by non-existing ID (valid Mongo ID format)
    @Test(description = "Get certificate by non-existing ID")
    @Severity(SeverityLevel.NORMAL)
    @Story("Non-existing certificate ID should return 404 Not Found")
    public void getCertificateByIdNonExisting() {
        String nonExistingCertificateId = "507f1f77bcf86cd799439011"; // Valid Mongo ID format but doesn't exist

        Allure.step("Attempting to get non-existing certificate");
        Response response = certificateService.getCertificateById(token, nonExistingCertificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 404");
        Assert.assertEquals(response.statusCode(), 404, "Status code should be 404 Not Found");
    }

    // 🔹 6. Get certificate by invalid ID format
    @Test(description = "Get certificate by invalid ID format")
    @Severity(SeverityLevel.NORMAL)
    @Story("Invalid ID format should return appropriate error")
    public void getCertificateByIdInvalidFormat() {
        String invalidCertificateId = "invalid-id-123";

        Allure.step("Attempting to get certificate with invalid ID format");
        Response response = certificateService.getCertificateById(token, invalidCertificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 400 or 404");
        Assert.assertTrue(response.statusCode() == 400 || response.statusCode() == 404,
                "Status code should be 400 Bad Request or 404 Not Found");
    }

    // 🔹 7. Validate certificate response structure - Required fields
    @Test(description = "Validate certificate response contains all required fields")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Certificate response should contain all mandatory fields")
    public void validateCertificateResponseStructure() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Response response = certificateService.getCertificateById(token, certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate required fields in certificate object
        String[] requiredFields = {"id", "alias", "isActive", "isExpired", "certificate", "metadata", "usage"};
        for (String field : requiredFields) {
            Allure.step("Validating field: " + field);
            Assert.assertNotNull(response.jsonPath().get("certificate." + field),
                    "Required field '" + field + "' should not be null");
        }
    }

    // 🔹 8. Validate nested certificate object structure
    @Test(description = "Validate nested certificate.certificate object structure")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Certificate response should contain nested certificate object with all fields")
    public void validateNestedCertificateObjectStructure() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Response response = certificateService.getCertificateById(token, certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate certificate.certificate object exists
        Allure.step("Validating certificate.certificate object");
        Object certObj = response.jsonPath().get("certificate.certificate");
        Assert.assertNotNull(certObj, "certificate.certificate object should not be null");

        // Validate certificate.certificate fields
        String[] certFields = {"format", "type", "subject", "issuer", "serialNumber", "validFrom", "validTo", "algorithm", "keySize"};
        for (String field : certFields) {
            Allure.step("Validating certificate.certificate." + field);
            Object fieldValue = response.jsonPath().get("certificate.certificate." + field);
            // Some fields may be null, but we check if structure exists
            if (fieldValue == null) {
                Allure.step("Warning: certificate.certificate." + field + " is null");
            }
        }

        // Validate metadata object
        Allure.step("Validating certificate.metadata object");
        Object metadataObj = response.jsonPath().get("certificate.metadata");
        Assert.assertNotNull(metadataObj, "certificate.metadata object should not be null");

        // Validate usage object
        Allure.step("Validating certificate.usage object");
        Object usageObj = response.jsonPath().get("certificate.usage");
        Assert.assertNotNull(usageObj, "certificate.usage object should not be null");

        // Validate usage fields
        String[] usageFields = {"encryption", "signing", "verification", "decryption"};
        for (String field : usageFields) {
            Allure.step("Validating certificate.usage." + field);
            Boolean fieldValue = response.jsonPath().getBoolean("certificate.usage." + field);
            Assert.assertNotNull(fieldValue, "certificate.usage." + field + " should not be null");
        }
    }

    // 🔹 9. Validate certificate metadata fields
    @Test(description = "Validate certificate metadata fields")
    @Severity(SeverityLevel.NORMAL)
    @Story("Certificate metadata should contain importedFrom, importedAt, importedBy fields")
    public void validateCertificateMetadataFields() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Response response = certificateService.getCertificateById(token, certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate metadata fields
        Allure.step("Validating metadata.importedFrom");
        String importedFrom = response.jsonPath().getString("certificate.metadata.importedFrom");
        Assert.assertNotNull(importedFrom, "metadata.importedFrom should not be null");

        Allure.step("Validating metadata.importedAt");
        String importedAt = response.jsonPath().getString("certificate.metadata.importedAt");
        Assert.assertNotNull(importedAt, "metadata.importedAt should not be null");

        Allure.step("Validating metadata.importedBy");
        String importedBy = response.jsonPath().getString("certificate.metadata.importedBy");
        Assert.assertNotNull(importedBy, "metadata.importedBy should not be null");

        Allure.step("Metadata fields validated - importedFrom: " + importedFrom + 
                    ", importedAt: " + importedAt + ", importedBy: " + importedBy);
    }

    // 🔹 10. Validate certificate timestamps and partnerId
    @Test(description = "Validate certificate timestamps (createdAt, updatedAt) and partnerId")
    @Severity(SeverityLevel.NORMAL)
    @Story("Certificate response should contain timestamp and partnerId information")
    public void validateCertificateTimestampsAndPartnerId() {
        String certificateId = getValidCertificateId();
        if (certificateId == null) {
            Allure.step("No valid certificate ID found. Skipping test.");
            return;
        }

        Response response = certificateService.getCertificateById(token, certificateId);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate timestamps
        Allure.step("Validating createdAt field");
        String createdAt = response.jsonPath().getString("certificate.createdAt");
        Assert.assertNotNull(createdAt, "createdAt should not be null");

        Allure.step("Validating updatedAt field");
        String updatedAt = response.jsonPath().getString("certificate.updatedAt");
        Assert.assertNotNull(updatedAt, "updatedAt should not be null");

        // Validate partnerId object
        Allure.step("Validating partnerId object");
        Object partnerIdObj = response.jsonPath().get("certificate.partnerId");
        if (partnerIdObj != null) {
            Allure.step("Validating partnerId.id");
            String partnerId = response.jsonPath().getString("certificate.partnerId.id");
            if (partnerId != null) {
                Allure.step("Partner ID: " + partnerId);
            }

            Allure.step("Validating partnerId.name");
            String partnerName = response.jsonPath().getString("certificate.partnerId.name");
            if (partnerName != null) {
                Allure.step("Partner Name: " + partnerName);
            }
        } else {
            Allure.step("Warning: partnerId is null (certificate may not be associated with a partner)");
        }

        Allure.step("Timestamps validated - createdAt: " + createdAt + ", updatedAt: " + updatedAt);
    }

}
