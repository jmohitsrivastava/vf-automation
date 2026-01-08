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

import static io.qameta.allure.Allure.addAttachment;

@Epic("Partner Module")
@Feature("Delete Partner API - Complete Tests")
public class DeletePartnerTests {

    private PartnerService partnerService;
    private String validToken;
    private List<String> partnersToCleanup = new ArrayList<>();

    @BeforeMethod
    @Step("Setup: Initialize PartnerService and fetch token")
    public void setup() {
        partnerService = new PartnerService();
        validToken = AuthUtil.getToken();
        Assert.assertNotNull(validToken, "Failed to get a valid token");
        addAttachment("Valid Token", validToken);
    }

    private PartnerRequest generateTempPartner() {
        PartnerRequest req = new PartnerRequest();
        req.setName("TempPartner-" + UUID.randomUUID());
        req.setAs2Id("AS2-" + UUID.randomUUID());
        req.setX509Alias("Alias-" + UUID.randomUUID());
        req.setEmail("temp+" + UUID.randomUUID() + "@mail.com");
        req.setIsaQualifier("ZZ");
        req.setIsaIdentifier(List.of("123456789"));
        req.setGsIdentifier(List.of("987654321"));
        return req;
    }

    @AfterMethod(alwaysRun = true)
    @Step("Cleanup after each test: Delete partners not yet deleted")
    public void cleanupAfterMethod() {
        List<String> toRemove = new ArrayList<>();
        for (String partnerId : partnersToCleanup) {
            Response resp = partnerService.deletePartner(validToken, partnerId);
            int status = resp.statusCode();
            if (status == 200 || status == 204 || status == 404) {
                toRemove.add(partnerId); // partner deleted or not found
            }
            addAttachment("Cleanup Partner Response: " + partnerId, resp.asString());
        }
        partnersToCleanup.removeAll(toRemove);
    }

    @AfterClass(alwaysRun = true)
    @Step("Final Cleanup after all tests")
    public void finalCleanup() {
        for (String partnerId : partnersToCleanup) {
            Response resp = partnerService.deletePartner(validToken, partnerId);
            System.out.println("Final Cleanup - Deleted Partner: " + partnerId + " => Status: " + resp.statusCode());
            addAttachment("Final Cleanup Response: " + partnerId, resp.asString());
        }
        partnersToCleanup.clear();
    }

    // ======= TEST CASES =======

    // 1. Create and Delete Partner dynamically
    @Test(description = "Create and Delete Partner dynamically")
    @Severity(SeverityLevel.CRITICAL)
    public void createAndDeletePartner() {
        PartnerRequest req = generateTempPartner();
        Response createRes = partnerService.createPartner(validToken, req);
        addAttachment("Create Partner Response", createRes.asPrettyString());
        Assert.assertEquals(createRes.statusCode(), 201);

        String partnerId = extractPartnerId(createRes);
        partnersToCleanup.add(partnerId);

        Response deleteRes = partnerService.deletePartner(validToken, partnerId);
        addAttachment("Delete Partner Response", deleteRes.asPrettyString());
        if (deleteRes.statusCode() == 200 || deleteRes.statusCode() == 204) {
            partnersToCleanup.remove(partnerId);
        }
    }

    // 2. Delete Non-existing Partner
    @Test(description = "Attempt to delete non-existing partner")
    @Severity(SeverityLevel.NORMAL)
    public void deleteNonExistingPartner() {
        String invalidPartnerId = "nonexisting-" + UUID.randomUUID();
        Response res = partnerService.deletePartner(validToken, invalidPartnerId);
        addAttachment("Delete Non-existing Partner Response", res.asPrettyString());
        Assert.assertTrue(res.statusCode() == 404 || res.statusCode() == 400);
    }

    // 3. Create multiple partners and cleanup
    @Test(description = "Create multiple partners and delete all in cleanup")
    @Severity(SeverityLevel.CRITICAL)
    public void createMultipleAndCleanup() {
        for (int i = 0; i < 3; i++) {
            PartnerRequest req = generateTempPartner();
            Response res = partnerService.createPartner(validToken, req);
            addAttachment("Create Partner " + i + " Response", res.asPrettyString());
            Assert.assertEquals(res.statusCode(), 201);

            String partnerId = extractPartnerId(res);
            partnersToCleanup.add(partnerId);
        }
    }

    // 4. Delete same partner twice
    @Test(description = "Delete same partner twice should fail second time")
    @Severity(SeverityLevel.NORMAL)
    public void deletePartnerTwice() {
        PartnerRequest req = generateTempPartner();
        Response createRes = partnerService.createPartner(validToken, req);
        addAttachment("Create Partner Response", createRes.asPrettyString());

        String partnerId = extractPartnerId(createRes);
        partnersToCleanup.add(partnerId);

        Response firstDelete = partnerService.deletePartner(validToken, partnerId);
        addAttachment("First Delete Response", firstDelete.asPrettyString());
        Assert.assertTrue(firstDelete.statusCode() == 200 || firstDelete.statusCode() == 204);

        Response secondDelete = partnerService.deletePartner(validToken, partnerId);
        addAttachment("Second Delete Response", secondDelete.asPrettyString());
        Assert.assertTrue(secondDelete.statusCode() == 404 || secondDelete.statusCode() == 400);

        partnersToCleanup.remove(partnerId);
    }

    // 5. Delete partner with invalid token
    @Test(description = "Delete partner with invalid token should fail")
    @Severity(SeverityLevel.NORMAL)
    public void deleteWithInvalidToken() {
        PartnerRequest req = generateTempPartner();
        Response createRes = partnerService.createPartner(validToken, req);
        String partnerId = extractPartnerId(createRes);
        partnersToCleanup.add(partnerId);

        Response res = partnerService.deletePartner("invalidToken", partnerId);
        Assert.assertEquals(res.statusCode(), 401); // Unauthorized
    }

    // 6. Delete partner immediately after creation
    @Test(description = "Delete partner immediately after creation")
    @Severity(SeverityLevel.CRITICAL)
    public void deleteImmediatelyAfterCreation() {
        PartnerRequest req = generateTempPartner();
        Response createRes = partnerService.createPartner(validToken, req);
        addAttachment("Create Partner Response", createRes.asPrettyString());

        String partnerId = extractPartnerId(createRes);
        partnersToCleanup.add(partnerId);

        Response deleteRes = partnerService.deletePartner(validToken, partnerId);
        addAttachment("Delete Partner Response", deleteRes.asPrettyString());
        if (deleteRes.statusCode() == 200 || deleteRes.statusCode() == 204) {
            partnersToCleanup.remove(partnerId);
        }
    }

    // 7. Create partner with missing name
    @Test(description = "Create partner with missing name and try delete")
    @Severity(SeverityLevel.NORMAL)
    public void deletePartnerWithMissingName() {
        PartnerRequest req = generateTempPartner();
        req.setName(null);
        Response createRes = partnerService.createPartner(validToken, req);
        Assert.assertEquals(createRes.statusCode(), 400);
    }

    // 8. Delete partner with empty ID
    @Test(description = "Delete partner with empty ID should fail")
    @Severity(SeverityLevel.NORMAL)
    public void deleteWithEmptyId() {
        Response res = partnerService.deletePartner(validToken, "");
        Assert.assertEquals(res.statusCode(), 404);
    }

    // 9. Delete partner with null ID
    @Test(description = "Delete partner with null ID should fail")
    @Severity(SeverityLevel.NORMAL)
    public void deleteWithNullId() {
        Response res = partnerService.deletePartner(validToken, null);
        Assert.assertEquals(res.statusCode(), 400);
    }

    // 10. Stress test: Create & delete 5 partners quickly
    @Test(description = "Create and delete 5 partners rapidly")
    @Severity(SeverityLevel.CRITICAL)
    public void createAndDeleteMultipleRapidly() {
        for (int i = 0; i < 5; i++) {
            PartnerRequest req = generateTempPartner();
            Response createRes = partnerService.createPartner(validToken, req);
            addAttachment("Create Partner " + i + " Response", createRes.asPrettyString());

            String partnerId = extractPartnerId(createRes);
            partnersToCleanup.add(partnerId);

            Response deleteRes = partnerService.deletePartner(validToken, partnerId);
            addAttachment("Delete Partner " + i + " Response", deleteRes.asPrettyString());

            if (deleteRes.statusCode() == 200 || deleteRes.statusCode() == 204) {
                partnersToCleanup.remove(partnerId);
            }
        }
    }

    // ===== Helper Method for ID extraction =====
    private String extractPartnerId(Response res) {
        String partnerId = res.jsonPath().getString("id");
        if (partnerId == null) partnerId = res.jsonPath().getString("data.id");
        if (partnerId == null) partnerId = res.jsonPath().getString("partner.id");
        Assert.assertNotNull(partnerId, "Partner ID is null! Response: " + res.asPrettyString());
        return partnerId;
    }

}
