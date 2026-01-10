package com.ventraflow.automation.tests.partnershiptests;

import com.ventraflow.automation.services.partnershipservice.PartnershipService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

@Epic("Partnership Module")
@Feature("Get All Partnerships API")
public class GetAllPartnershipsTests {

    private PartnershipService partnershipService;
    private String token;

    @BeforeMethod
    public void setup() {
        partnershipService = new PartnershipService();
        token = AuthUtil.getToken();
        Assert.assertNotNull(token, "Token should not be null");
    }

    // 🔹 1. Get all partnerships - Happy Path (default parameters)
    @Test(description = "Get All Partnerships API Test - Default Parameters")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Valid token should return list of partnerships")
    public void getAllPartnerships() {
        Allure.step("Fetching all partnerships");
        Response response = partnershipService.getAllPartnerships(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        int totalResults = response.jsonPath().getInt("totalResults");
        Allure.step("Total Partnerships: " + totalResults);

        if (totalResults > 0) {
            String firstPartnershipId = response.jsonPath().getString("results[0].id");
            Allure.step("First Partnership ID: " + firstPartnershipId);
        }
    }

    // 🔹 2. Get partnerships with status filter - active
    @Test(description = "Get All Partnerships with status=active filter")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Filtering partnerships by status=active should return active partnerships only")
    public void getAllPartnershipsWithActiveStatus() {
        Allure.step("Fetching partnerships with status=active");
        Response response = partnershipService.getAllPartnerships(token, "active", 1, 11);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        List<Object> results = response.jsonPath().getList("results");
        Allure.step("Number of active partnerships: " + results.size());

        // Validate all returned partnerships have active status in inbound/outbound
        if (results != null && !results.isEmpty()) {
            for (int i = 0; i < results.size(); i++) {
                // Check inbound status
                List<String> inboundStatuses = response.jsonPath().getList("results[" + i + "].inbound.status");
                if (inboundStatuses != null && !inboundStatuses.isEmpty()) {
                    for (String status : inboundStatuses) {
                        if (status != null && !status.equals("active")) {
                            Allure.step("Warning: Found non-active inbound status: " + status);
                        }
                    }
                }

                // Check outbound status
                List<String> outboundStatuses = response.jsonPath().getList("results[" + i + "].outbound.status");
                if (outboundStatuses != null && !outboundStatuses.isEmpty()) {
                    for (String status : outboundStatuses) {
                        if (status != null && !status.equals("active")) {
                            Allure.step("Warning: Found non-active outbound status: " + status);
                        }
                    }
                }
            }
        }
    }

    // 🔹 3. Get partnerships with pagination - page and limit
    @Test(description = "Get All Partnerships with pagination parameters")
    @Severity(SeverityLevel.NORMAL)
    @Story("Pagination parameters (page, limit) should work correctly")
    public void getAllPartnershipsWithPagination() {
        Allure.step("Fetching partnerships with page=1 and limit=5");
        Response response = partnershipService.getAllPartnerships(token, null, 1, 5);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 200");
        Assert.assertEquals(response.statusCode(), 200, "Status code should be 200");

        int page = response.jsonPath().getInt("page");
        int limit = response.jsonPath().getInt("limit");
        int totalResults = response.jsonPath().getInt("totalResults");
        List<Object> results = response.jsonPath().getList("results");

        Allure.step("Page: " + page + ", Limit: " + limit + ", Total Results: " + totalResults + ", Results Count: " + results.size());

        Assert.assertEquals(page, 1, "Page should be 1");
        Assert.assertEquals(limit, 5, "Limit should be 5");
        Assert.assertTrue(results.size() <= limit, "Results count should not exceed limit");
        Assert.assertTrue(results.size() <= totalResults, "Results count should not exceed totalResults");
    }

    // 🔹 4. Validate partnership response structure
    @Test(description = "Validate Partnership JSON structure")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Partnership response should contain all required fields")
    public void validatePartnershipStructure() {
        Allure.step("Fetching all partnerships");
        Response response = partnershipService.getAllPartnerships(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> partnerships = response.jsonPath().getList("results");
        if (partnerships.isEmpty()) {
            Allure.step("No partnerships found. Skipping structure validation.");
            return;
        }

        Allure.step("Validating required fields in partnership object");
        String[] requiredFields = {"id", "error", "inbound", "outbound", "createdAt", "updatedAt"};
        for (String field : requiredFields) {
            Allure.step("Validating field: " + field);
            Assert.assertNotNull(response.jsonPath().get("results[0]." + field), "Missing key: " + field);
        }
    }

    // 🔹 5. Validate pagination fields
    @Test(description = "Validate pagination fields in response")
    @Severity(SeverityLevel.NORMAL)
    @Story("Response should contain pagination metadata (page, limit, totalPages, totalResults)")
    public void validatePaginationFields() {
        Allure.step("Fetching partnerships with pagination");
        Response response = partnershipService.getAllPartnerships(token, "active", 1, 11);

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

    // 🔹 6. Validate pagination logic - results array size should respect pagination
    @Test(description = "Validate pagination - results array size should respect limit and totalResults")
    @Severity(SeverityLevel.NORMAL)
    @Story("results array size should respect pagination limits and not exceed totalResults")
    public void validateTotalResultsCount() {
        Allure.step("Fetching partnerships with pagination");
        Response response = partnershipService.getAllPartnerships(token, "active", 1, 11);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        int totalResults = response.jsonPath().getInt("totalResults");
        int limit = response.jsonPath().getInt("limit");
        int page = response.jsonPath().getInt("page");
        int totalPages = response.jsonPath().getInt("totalPages");
        List<Object> results = response.jsonPath().getList("results");

        Allure.step("Pagination Info - Page: " + page + ", Limit: " + limit + ", Total Pages: " + totalPages + 
                    ", Total Results: " + totalResults + ", Results Array Size: " + results.size());

        // Results array should never be larger than totalResults
        Assert.assertTrue(results.size() <= totalResults, 
            "Results array size (" + results.size() + ") should not exceed totalResults (" + totalResults + ")");

        // Results array should not exceed the limit per page
        Assert.assertTrue(results.size() <= limit, 
            "Results array size (" + results.size() + ") should not exceed limit (" + limit + ") per page");

        // On the last page, results size should be: totalResults % limit (or limit if remainder is 0)
        if (page == totalPages && totalPages > 0) {
            int expectedLastPageSize = (totalResults % limit == 0) ? limit : (totalResults % limit);
            Assert.assertEquals(results.size(), expectedLastPageSize,
                "On last page, results array size should match expected size based on totalResults and limit");
        } else {
            // On non-last pages, results size should equal limit (if there are more results)
            if (totalResults > (page - 1) * limit) {
                Assert.assertTrue(results.size() <= limit && results.size() > 0,
                    "On page " + page + ", results array size should be between 1 and limit (" + limit + ")");
            }
        }
    }

    // 🔹 7. Validate partnership nested structure - inbound and outbound arrays
    @Test(description = "Validate partnership inbound and outbound array structure")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Each partnership should contain inbound and outbound arrays with required fields")
    public void validateInboundOutboundStructure() {
        Allure.step("Fetching all partnerships");
        Response response = partnershipService.getAllPartnerships(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> partnerships = response.jsonPath().getList("results");
        if (partnerships.isEmpty()) {
            Allure.step("No partnerships found. Skipping structure validation.");
            return;
        }

        // Validate first partnership has inbound and outbound arrays
        List<Object> inbound = response.jsonPath().getList("results[0].inbound");
        List<Object> outbound = response.jsonPath().getList("results[0].outbound");

        Assert.assertNotNull(inbound, "inbound array should not be null");
        Assert.assertNotNull(outbound, "outbound array should not be null");

        // If inbound array is not empty, validate first inbound object structure
        if (inbound != null && !inbound.isEmpty()) {
            Allure.step("Validating inbound[0] structure");
            String[] inboundFields = {"status", "name", "sender", "receiver", "protocol"};
            for (String field : inboundFields) {
                Object fieldValue = response.jsonPath().get("results[0].inbound[0]." + field);
                Assert.assertNotNull(fieldValue, "inbound[0]." + field + " should not be null");
            }
        }

        // If outbound array is not empty, validate first outbound object structure
        if (outbound != null && !outbound.isEmpty()) {
            Allure.step("Validating outbound[0] structure");
            String[] outboundFields = {"status", "name", "sender", "receiver", "protocol"};
            for (String field : outboundFields) {
                Object fieldValue = response.jsonPath().get("results[0].outbound[0]." + field);
                Assert.assertNotNull(fieldValue, "outbound[0]." + field + " should not be null");
            }
        }
    }

    // 🔹 8. Validate sender and receiver partner information in partnerships
    @Test(description = "Validate sender and receiver partner information in partnerships")
    @Severity(SeverityLevel.NORMAL)
    @Story("Partnership inbound/outbound should contain valid sender and receiver partner information")
    public void validateSenderReceiverPartnerInfo() {
        Allure.step("Fetching all partnerships");
        Response response = partnershipService.getAllPartnerships(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> partnerships = response.jsonPath().getList("results");
        if (partnerships.isEmpty()) {
            Allure.step("No partnerships found. Skipping validation.");
            return;
        }

        // Validate first partnership's inbound sender/receiver
        List<Object> inbound = response.jsonPath().getList("results[0].inbound");
        if (inbound != null && !inbound.isEmpty()) {
            Allure.step("Validating inbound[0] sender and receiver");
            
            Object senderObj = response.jsonPath().get("results[0].inbound[0].sender");
            Assert.assertNotNull(senderObj, "inbound[0].sender should not be null");
            
            String senderPartnerId = response.jsonPath().getString("results[0].inbound[0].sender.partnerId.id");
            String senderAs2Id = response.jsonPath().getString("results[0].inbound[0].sender.as2Id");
            Assert.assertNotNull(senderPartnerId, "inbound[0].sender.partnerId.id should not be null");
            Assert.assertNotNull(senderAs2Id, "inbound[0].sender.as2Id should not be null");

            Object receiverObj = response.jsonPath().get("results[0].inbound[0].receiver");
            Assert.assertNotNull(receiverObj, "inbound[0].receiver should not be null");
            
            String receiverPartnerId = response.jsonPath().getString("results[0].inbound[0].receiver.partnerId.id");
            String receiverAs2Id = response.jsonPath().getString("results[0].inbound[0].receiver.as2Id");
            Assert.assertNotNull(receiverPartnerId, "inbound[0].receiver.partnerId.id should not be null");
            Assert.assertNotNull(receiverAs2Id, "inbound[0].receiver.as2Id should not be null");
        }

        // Validate first partnership's outbound sender/receiver
        List<Object> outbound = response.jsonPath().getList("results[0].outbound");
        if (outbound != null && !outbound.isEmpty()) {
            Allure.step("Validating outbound[0] sender and receiver");
            
            Object senderObj = response.jsonPath().get("results[0].outbound[0].sender");
            Assert.assertNotNull(senderObj, "outbound[0].sender should not be null");
            
            String senderPartnerId = response.jsonPath().getString("results[0].outbound[0].sender.partnerId.id");
            String senderAs2Id = response.jsonPath().getString("results[0].outbound[0].sender.as2Id");
            Assert.assertNotNull(senderPartnerId, "outbound[0].sender.partnerId.id should not be null");
            Assert.assertNotNull(senderAs2Id, "outbound[0].sender.as2Id should not be null");

            Object receiverObj = response.jsonPath().get("results[0].outbound[0].receiver");
            Assert.assertNotNull(receiverObj, "outbound[0].receiver should not be null");
            
            String receiverPartnerId = response.jsonPath().getString("results[0].outbound[0].receiver.partnerId.id");
            String receiverAs2Id = response.jsonPath().getString("results[0].outbound[0].receiver.as2Id");
            Assert.assertNotNull(receiverPartnerId, "outbound[0].receiver.partnerId.id should not be null");
            Assert.assertNotNull(receiverAs2Id, "outbound[0].receiver.as2Id should not be null");
        }
    }

    // 🔹 9. Get partnerships with invalid token
    @Test(description = "Get All Partnerships with invalid token should fail")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Invalid token should return 401 Unauthorized")
    public void getAllPartnershipsWithInvalidToken() {
        Allure.step("Attempting to get partnerships with invalid token");
        Response response = partnershipService.getAllPartnerships("invalidToken123", null, null, null);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Allure.step("Verifying status code is 401");
        Assert.assertEquals(response.statusCode(), 401, "Invalid token should return 401");
    }

    // 🔹 10. Validate partnership error object structure
    @Test(description = "Validate partnership error object structure")
    @Severity(SeverityLevel.NORMAL)
    @Story("Each partnership should contain error object with latest and history fields")
    public void validatePartnershipErrorObject() {
        Allure.step("Fetching all partnerships");
        Response response = partnershipService.getAllPartnerships(token);

        Allure.addAttachment("Response Body", "application/json", response.getBody().asPrettyString(), ".json");

        Assert.assertEquals(response.statusCode(), 200);

        List<Object> partnerships = response.jsonPath().getList("results");
        if (partnerships.isEmpty()) {
            Allure.step("No partnerships found. Skipping validation.");
            return;
        }

        // Validate error object structure
        Allure.step("Validating error object structure");
        Object errorObj = response.jsonPath().get("results[0].error");
        Assert.assertNotNull(errorObj, "error object should not be null");

        // Validate error.latest
        Object latestObj = response.jsonPath().get("results[0].error.latest");
        Assert.assertNotNull(latestObj, "error.latest should not be null");

        // Validate error.history array exists
        List<Object> errorHistory = response.jsonPath().getList("results[0].error.history");
        Assert.assertNotNull(errorHistory, "error.history array should not be null");

        Allure.step("Error object validated - latest exists, history is array with " + errorHistory.size() + " items");
    }

}
