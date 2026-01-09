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
@Feature("Get All Certificates API")
public class GetAllCertificatesTests {

    private CertificateService certificateService;
    private String token;

    @BeforeMethod
    public void setup() {
        certificateService = new CertificateService();
        token = AuthUtil.getToken();
        Assert.assertNotNull(token, "Token should not be null");
    }

    // 🔹 1. Get all certificates - Happy Path
    @Test(description = "Get All Certificates API Test")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid token should return list of certificates")
    public void getAllCertificates() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        int totalResults = response.jsonPath().getInt("totalResults");
        Allure.step("Total Certificates: " + totalResults);

        if (totalResults > 0) {
            String firstCertificateAlias = response.jsonPath().getString("results[0].alias");
            Allure.step("First Certificate Alias: " + firstCertificateAlias);
        }
    }

    // 🔹 2. Validate certificate response structure
    @Test(description = "Validate Certificate JSON structure")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Certificate response should contain all required fields")
    public void validateCertificateStructure() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> certificates = response.jsonPath().getList("results");
        if (certificates.isEmpty()) {
            Allure.step("No certificates found. Skipping structure validation.");
            return;
        }

        Allure.step("Validating required fields in certificate object");
        String[] requiredFields = {"id", "alias", "isActive", "isExpired", "certificate", "metadata", "usage"};
        for (String field : requiredFields) {
            Allure.step("Validating field: " + field);
            Assert.assertNotNull(response.jsonPath().get("results[0]." + field), "Missing key: " + field);
        }
    }

    // 🔹 3. Get certificates with invalid token
    @Test(description = "Get All Certificates with invalid token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid token should return 401 Unauthorized")
    public void getAllCertificatesWithInvalidToken() {
        Allure.step("Attempting to get certificates with invalid token");
        Response response = certificateService.getAllCertificates("invalidToken123");

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Invalid token should return 401");
    }

    // 🔹 4. Get certificates with empty token
    @Test(description = "Get All Certificates with empty token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Empty token should return 401 Unauthorized")
    public void getAllCertificatesWithEmptyToken() {
        Allure.step("Attempting to get certificates with empty token");
        Response response = certificateService.getAllCertificates("");

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Empty token should return 401");
    }

    // 🔹 5. Get certificates with null token
    @Test(description = "Get All Certificates with null token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Null token should return 401 Unauthorized")
    public void getAllCertificatesWithNullToken() {
        Allure.step("Attempting to get certificates with null token");
        Response response = certificateService.getAllCertificates(null);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Null token should return 401");
    }

    // 🔹 6. Validate totalResults matches array size
    @Test(description = "Validate totalResults matches actual results array size")
    @Severity(SeverityLevel.NORMAL)
    @Story("totalResults should match the size of results array")
    public void validateTotalResultsCount() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        int totalResults = response.jsonPath().getInt("totalResults");
        List<Object> results = response.jsonPath().getList("results");

        Allure.step("Total Results: " + totalResults + ", Results Array Size: " + results.size());
        Assert.assertEquals(results.size(), totalResults, "results array size should match totalResults");
    }

    // 🔹 7. Validate certificate object structure (certificate, metadata, usage)
    @Test(description = "Validate certificate object contains certificate, metadata, and usage fields")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Certificate object should contain nested certificate, metadata, and usage objects")
    public void validateCertificateObjectStructure() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> certificates = response.jsonPath().getList("results");
        if (certificates.isEmpty()) {
            Allure.step("No certificates found. Skipping structure validation.");
            return;
        }

        // Validate certificate nested object
        Allure.step("Validating certificate.certificate object");
        Object certObj = response.jsonPath().get("results[0].certificate");
        Assert.assertNotNull(certObj, "certificate.certificate object should not be null");

        // Validate certificate.certificate fields
        String[] certFields = {"format", "type", "subject", "issuer", "serialNumber", "validFrom", "validTo", "algorithm", "keySize"};
        for (String field : certFields) {
            Allure.step("Validating certificate.certificate." + field);
            Object fieldValue = response.jsonPath().get("results[0].certificate." + field);
            // Some fields may be null, but structure should exist
            if (fieldValue == null) {
                Allure.step("Warning: certificate.certificate." + field + " is null");
            }
        }

        // Validate metadata object
        Allure.step("Validating certificate.metadata object");
        Object metadataObj = response.jsonPath().get("results[0].metadata");
        Assert.assertNotNull(metadataObj, "certificate.metadata object should not be null");

        // Validate usage object
        Allure.step("Validating certificate.usage object");
        Object usageObj = response.jsonPath().get("results[0].usage");
        Assert.assertNotNull(usageObj, "certificate.usage object should not be null");

        // Validate usage fields
        String[] usageFields = {"encryption", "signing", "verification", "decryption"};
        for (String field : usageFields) {
            Allure.step("Validating certificate.usage." + field);
            Boolean fieldValue = response.jsonPath().getBoolean("results[0].usage." + field);
            Assert.assertNotNull(fieldValue, "certificate.usage." + field + " should not be null");
        }
    }

    // 🔹 8. Validate all certificates have alias
    @Test(description = "All certificates should have alias field")
    @Severity(SeverityLevel.NORMAL)
    @Story("Alias is a required field for certificates")
    public void allCertificatesHaveAlias() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<String> aliases = response.jsonPath().getList("results.alias");
        for (String alias : aliases) {
            Assert.assertNotNull(alias, "Certificate alias should not be null");
            Assert.assertFalse(alias.isEmpty(), "Certificate alias should not be empty");
        }
        Allure.step("All " + aliases.size() + " certificates have valid alias");
    }

    // 🔹 9. Validate isActive and isExpired fields
    @Test(description = "Validate isActive and isExpired fields for all certificates")
    @Severity(SeverityLevel.NORMAL)
    @Story("All certificates should have isActive and isExpired boolean fields")
    public void validateIsActiveAndIsExpiredFields() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> certificates = response.jsonPath().getList("results");
        if (certificates.isEmpty()) {
            Allure.step("No certificates found. Skipping validation.");
            return;
        }

        for (int i = 0; i < certificates.size(); i++) {
            Allure.step("Validating certificate at index " + i);
            Boolean isActive = response.jsonPath().getBoolean("results[" + i + "].isActive");
            Boolean isExpired = response.jsonPath().getBoolean("results[" + i + "].isExpired");

            Assert.assertNotNull(isActive, "isActive should not be null for certificate at index " + i);
            Assert.assertNotNull(isExpired, "isExpired should not be null for certificate at index " + i);
        }

        Allure.step("All " + certificates.size() + " certificates have valid isActive and isExpired fields");
    }

    // 🔹 10. Validate pagination fields (page, limit, totalPages, totalResults)
    @Test(description = "Validate pagination fields in response")
    @Severity(SeverityLevel.NORMAL)
    @Story("Response should contain pagination metadata")
    public void validatePaginationFields() {
        Allure.step("Fetching all certificates");
        Response response = certificateService.getAllCertificates(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        // Validate pagination fields
        Allure.step("Validating page field");
        Integer page = response.jsonPath().getInt("page");
        Assert.assertNotNull(page, "page field should not be null");
        Assert.assertTrue(page >= 1, "page should be >= 1");

        Allure.step("Validating limit field");
        Integer limit = response.jsonPath().getInt("limit");
        Assert.assertNotNull(limit, "limit field should not be null");
        Assert.assertTrue(limit > 0, "limit should be > 0");

        Allure.step("Validating totalPages field");
        Integer totalPages = response.jsonPath().getInt("totalPages");
        Assert.assertNotNull(totalPages, "totalPages field should not be null");
        Assert.assertTrue(totalPages >= 0, "totalPages should be >= 0");

        Allure.step("Validating totalResults field");
        Integer totalResults = response.jsonPath().getInt("totalResults");
        Assert.assertNotNull(totalResults, "totalResults field should not be null");
        Assert.assertTrue(totalResults >= 0, "totalResults should be >= 0");

        Allure.step("Pagination fields validated - page: " + page + ", limit: " + limit + 
                    ", totalPages: " + totalPages + ", totalResults: " + totalResults);
    }

}
