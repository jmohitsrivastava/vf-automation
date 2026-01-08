package com.ventraflow.automation.tests.partnertests;

import com.ventraflow.automation.models.partnersmodels.PartnerRequest;
import com.ventraflow.automation.services.partnerservice.PartnerService;
import com.ventraflow.automation.utils.AuthUtil;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterMethod;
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

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        for (String partnerId : partnerIdsToCleanup) {
            Response resp = partnerService.deletePartner(token, partnerId);
            System.out.println("Deleted Partner: " + partnerId + " => Status: " + resp.statusCode());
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

        Assert.assertEquals(response.statusCode(), 201, "Expected status 201 Created");

        String partnerId = response.jsonPath().getString("id");
        if (partnerId == null) partnerId = response.jsonPath().getString("data.id");
        if (partnerId == null) partnerId = response.jsonPath().getString("partner.id");

        Assert.assertNotNull(partnerId, "Partner ID should not be null");

        partnerIdsToCleanup.add(partnerId);
    }


    @Test(description = "Duplicate Partner Creation should fail")
    @Severity(SeverityLevel.NORMAL)
    @Story("Duplicate validation")
    public void duplicatePartnerShouldFail() {

        PartnerRequest req = generateValidPartner();
        Response res1 = partnerService.createPartner(token, req);

        String partnerId = res1.jsonPath().getString("partner.id");
        Assert.assertNotNull(partnerId, "First partner creation failed unexpectedly");
        partnerIdsToCleanup.add(partnerId);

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
        Assert.assertEquals(res.statusCode(), 400, "Expected 400 for invalid email");
    }

    @Test(description = "Missing Partner Name should fail")
    public void missingNameShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setName(null);

        Response res = partnerService.createPartner(token, req);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing AS2 ID should fail")
    public void missingAs2ShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setAs2Id(null);

        Response res = partnerService.createPartner(token, req);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing X509 Alias should fail")
    public void missingX509ShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setX509Alias(null);

        Response res = partnerService.createPartner(token, req);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing ISA Qualifier should fail")
    public void missingQualifierShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setIsaQualifier(null);

        Response res = partnerService.createPartner(token, req);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing ISA Identifier should fail")
    public void missingIsaIdentifierShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setIsaIdentifier(null);

        Response res = partnerService.createPartner(token, req);
        Assert.assertEquals(res.statusCode(), 400);
    }

    @Test(description = "Missing GS Identifier should fail")
    public void missingGsIdentifierShouldFail() {
        PartnerRequest req = generateValidPartner();
        req.setGsIdentifier(null);

        Response res = partnerService.createPartner(token, req);
        Assert.assertEquals(res.statusCode(), 400);
    }
}
