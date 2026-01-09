package com.ventraflow.automation.tests.partnertests;

import com.ventraflow.automation.models.partnersmodels.PartnerRequest;
import com.ventraflow.automation.services.partnerservice.PartnerService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.*;

@Epic("Partner Module")
@Feature("Create Partner API")
public class CreatePartnerTests {

    private PartnerService partnerService;
    private String token;
    private List<String> partnerIdsToCleanup = new ArrayList<>();

    @BeforeClass
    public void setup() {
        partnerService = new PartnerService();
        token = AuthUtil.getToken();
    }

    private PartnerRequest generateValidPartner() {
        PartnerRequest req = new PartnerRequest();
        req.setName("TradingPartner-" + UUID.randomUUID());
        req.setAs2Id("AS2-" + UUID.randomUUID());
        req.setX509Alias("Alias-" + UUID.randomUUID());
        req.setEmail("partner+" + UUID.randomUUID() + "@mail.com");
        req.setIsaQualifier("ZZ");
        req.setIsaIdentifier(List.of("123456789"));
        req.setGsIdentifier(List.of("987654321"));
        return req;
    }

    // Helper method to extract partner ID and add to cleanup list (safety check)
    private void addPartnerToCleanupIfCreated(Response response) {
        if (response.statusCode() == 201) {
            String partnerId = response.jsonPath().getString("id");
            if (partnerId == null) partnerId = response.jsonPath().getString("data.id");
            if (partnerId == null) partnerId = response.jsonPath().getString("partner.id");
            
            if (partnerId != null) {
                partnerIdsToCleanup.add(partnerId);
                Allure.step("Partner created unexpectedly, added to cleanup: " + partnerId);
            }
        }
    }

    @AfterMethod(alwaysRun = true)
    @Step("Cleanup after each test: Delete created partners")
    public void cleanup() {
        List<String> toRemove = new ArrayList<>();
        for (String partnerId : partnerIdsToCleanup) {
            try {
                Response resp = partnerService.deletePartner(token, partnerId);
                int statusCode = resp.statusCode();
                Allure.addAttachment("Delete Partner Response: " + partnerId, "application/json", resp.getBody().asPrettyString(), ".json");
                
                if (statusCode == 200 || statusCode == 204 || statusCode == 404) {
                    toRemove.add(partnerId); // Partner deleted or not found
                    Allure.step("Successfully deleted partner: " + partnerId);
                } else {
                    Allure.step("Warning: Failed to delete partner " + partnerId + " with status: " + statusCode);
                }
                System.out.println("Deleted Partner: " + partnerId + " => Status: " + statusCode);
            } catch (Exception e) {
                Allure.step("Error deleting partner " + partnerId + ": " + e.getMessage());
                System.err.println("Error deleting partner " + partnerId + ": " + e.getMessage());
            }
        }
        partnerIdsToCleanup.removeAll(toRemove);
    }

    @AfterClass(alwaysRun = true)
    @Step("Final cleanup: Ensure all created partners are deleted")
    public void finalCleanup() {
        if (partnerIdsToCleanup.isEmpty()) {
            Allure.step("No partners to cleanup - all partners already deleted");
            return;
        }
        
        Allure.step("Final cleanup: Deleting " + partnerIdsToCleanup.size() + " remaining partners");
        for (String partnerId : new ArrayList<>(partnerIdsToCleanup)) {
            try {
                Response resp = partnerService.deletePartner(token, partnerId);
                int statusCode = resp.statusCode();
                Allure.addAttachment("Final Cleanup - Delete Partner: " + partnerId, "application/json", resp.getBody().asPrettyString(), ".json");
                
                if (statusCode == 200 || statusCode == 204 || statusCode == 404) {
                    partnerIdsToCleanup.remove(partnerId);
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
        partnerIdsToCleanup.clear();
    }

    @Test(description = "Create Partner Successfully")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Valid flow")
    public void createPartnerSuccess() {

        PartnerRequest req = generateValidPartner();
        Response response = partnerService.createPartner(token, req);

        Allure.addAttachment("Response", response.asPrettyString());

        // Extract partner ID before assertion (in case assertion fails)
        String partnerId = null;
        if (response.statusCode() == 201) {
            partnerId = response.jsonPath().getString("id");
            if (partnerId == null) partnerId = response.jsonPath().getString("data.id");
            if (partnerId == null) partnerId = response.jsonPath().getString("partner.id");
            
            // Add to cleanup list even if assertion fails
            if (partnerId != null) {
                partnerIdsToCleanup.add(partnerId);
            }
        }

        Assert.assertEquals(response.statusCode(), 201, "Expected status 201 Created");
        Assert.assertNotNull(partnerId, "Partner ID should not be null");
    }


    @Test(description = "Duplicate Partner Creation should fail")
    @Severity(SeverityLevel.NORMAL)
    @Story("Duplicate validation")
    public void duplicatePartnerShouldFail() {

        PartnerRequest req = generateValidPartner();
        Response res1 = partnerService.createPartner(token, req);

        // Extract partner ID and add to cleanup list
        String partnerId = null;
        if (res1.statusCode() == 201) {
            partnerId = res1.jsonPath().getString("partner.id");
            if (partnerId == null) partnerId = res1.jsonPath().getString("id");
            if (partnerId == null) partnerId = res1.jsonPath().getString("data.id");
            
            if (partnerId != null) {
                partnerIdsToCleanup.add(partnerId);
            }
        }
        
        Assert.assertEquals(res1.statusCode(), 201, "First partner should be created successfully");
        Assert.assertNotNull(partnerId, "First partner creation failed unexpectedly - Partner ID is null");

        Response res2 = partnerService.createPartner(token, req);

        Allure.addAttachment("Duplicate Response", res2.asPrettyString());
        Assert.assertEquals(res2.statusCode(), 400, "Expected 400 duplicate validation failure");
    }

    @Test(description = "Email format invalid should fail")
    @Severity(SeverityLevel.NORMAL)
    @Story("Email validation")
    public void invalidEmailShouldFail() {

        PartnerRequest req = generateValidPartner();
        req.setEmail("notanemail");

        Response res = partnerService.createPartner(token, req);
        
        // Safety: If partner was created unexpectedly, add to cleanup
        addPartnerToCleanupIfCreated(res);
        
        Assert.assertEquals(res.statusCode(), 400, "Expected 400 for invalid email");
    }

    @Test(description = "Missing Partner Name should fail")
    public void missingNameShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setName(null);

        Response res = partnerService.createPartner(token, req);
        addPartnerToCleanupIfCreated(res);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing AS2 ID should fail")
    public void missingAs2ShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setAs2Id(null);

        Response res = partnerService.createPartner(token, req);
        addPartnerToCleanupIfCreated(res);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing X509 Alias should fail")
    public void missingX509ShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setX509Alias(null);

        Response res = partnerService.createPartner(token, req);
        addPartnerToCleanupIfCreated(res);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing ISA Qualifier should fail")
    public void missingQualifierShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setIsaQualifier(null);

        Response res = partnerService.createPartner(token, req);
        addPartnerToCleanupIfCreated(res);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing ISA Identifier should fail")
    public void missingIsaIdentifierShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setIsaIdentifier(null);

        Response res = partnerService.createPartner(token, req);
        addPartnerToCleanupIfCreated(res);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing GS Identifier should fail")
    public void missingGsIdentifierShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setGsIdentifier(null);

        Response res = partnerService.createPartner(token, req);
        addPartnerToCleanupIfCreated(res);
        Assert.assertEquals(res.statusCode(), 400);
    }
}
