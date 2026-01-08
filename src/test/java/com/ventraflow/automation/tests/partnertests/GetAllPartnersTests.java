package com.ventraflow.automation.tests.partnertests;

import com.ventraflow.automation.services.partnerservice.PartnerService;
import com.ventraflow.automation.utils.AuthUtil;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

public class GetAllPartnersTests {

    private PartnerService partnerService;
    private String token;

    @BeforeMethod
    public void setup() {
        partnerService = new PartnerService();
        token = AuthUtil.getToken(); // valid bearer token
        Assert.assertNotNull(token, "Token should not be null");
    }

    // 1️⃣ Basic: Get all partners
    @Test(description = "Get All Partners API Test")
    public void getAllPartners() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        int totalResults = response.jsonPath().getInt("totalResults");
        System.out.println("Total Partners: " + totalResults);

        if (totalResults > 0) {
            String firstPartnerName = response.jsonPath().getString("results[0].name");
            System.out.println("First Partner Name: " + firstPartnerName);
        }
    }

    // 2️⃣ Validate partner object structure
    @Test(description = "Validate Partner JSON structure")
    public void validatePartnerStructure() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        List<Object> partners = response.jsonPath().getList("results");
        Assert.assertTrue(partners.size() > 0, "There should be at least one partner");

        String[] expectedKeys = {"id", "name", "as2Id", "email", "status", "myCompany"};
        for (String key : expectedKeys) {
            Assert.assertNotNull(response.jsonPath().get("results[0]." + key), "Missing key: " + key);
        }
    }

    // 3️⃣ Invalid token scenario
    @Test(description = "Get All Partners with invalid token should fail")
    public void getAllPartnersWithInvalidToken() {
        Response response = partnerService.getAllPartners("invalidToken123");
        Assert.assertEquals(response.statusCode(), 401, "Invalid token should return 401");
    }

    // 4️⃣ Validate totalResults matches array size
    @Test(description = "Validate totalResults matches actual results array size")
    public void validateTotalResultsCount() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        int totalResults = response.jsonPath().getInt("totalResults");
        List<Object> results = response.jsonPath().getList("results");

        Assert.assertEquals(results.size(), totalResults, "results array size should match totalResults");
    }

    // 5️⃣ Check all partners have valid status
    @Test(description = "Check all partners have status")
    public void allPartnersHaveStatus() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        List<String> statuses = response.jsonPath().getList("results.status");
        for (String status : statuses) {
            Assert.assertNotNull(status, "Partner status should not be null");
            Assert.assertTrue(status.matches("active|inactive|registered|saved"),
                    "Unexpected status value: " + status);
        }
    }

    // 6️⃣ Check email is not null for all partners
    @Test(description = "All partners should have email")
    public void allPartnersHaveEmail() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        List<String> emails = response.jsonPath().getList("results.email");
        for (String email : emails) {
            Assert.assertNotNull(email, "Partner email should not be null");
            Assert.assertTrue(email.contains("@"), "Partner email should be valid: " + email);
        }
    }

    // 7️⃣ Verify AS2 ID is not empty
    @Test(description = "All partners should have AS2 ID")
    public void allPartnersHaveAs2Id() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        List<String> as2Ids = response.jsonPath().getList("results.as2Id");
        for (String as2Id : as2Ids) {
            Assert.assertNotNull(as2Id, "AS2 ID should not be null");
            Assert.assertFalse(as2Id.isEmpty(), "AS2 ID should not be empty");
        }
    }

    // 8️⃣ Verify myCompany field
    @Test(description = "All partners should have myCompany field")
    public void allPartnersHaveMyCompany() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        List<String> companies = response.jsonPath().getList("results.myCompany");
        for (String company : companies) {
            Assert.assertNotNull(company, "myCompany should not be null");
            Assert.assertFalse(company.isEmpty(), "myCompany should not be empty");
        }
    }

    // 9️⃣ Validate first partner details are correct (example check)
    @Test(description = "Validate first partner details are correct")
    public void firstPartnerDetailsValidation() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        String firstPartnerName = response.jsonPath().getString("results[0].name");
        String firstPartnerEmail = response.jsonPath().getString("results[0].email");

        Assert.assertNotNull(firstPartnerName, "First partner name should not be null");
        Assert.assertNotNull(firstPartnerEmail, "First partner email should not be null");
    }

    // 🔟 Verify that results array is not empty when totalResults > 0
    @Test(description = "Results array should not be empty if totalResults > 0")
    public void resultsArrayNotEmpty() {
        Response response = partnerService.getAllPartners(token);
        Assert.assertEquals(response.statusCode(), 200);

        int totalResults = response.jsonPath().getInt("totalResults");
        List<Object> results = response.jsonPath().getList("results");

        if (totalResults > 0) {
            Assert.assertFalse(results.isEmpty(), "Results array should not be empty");
        }
    }
}
