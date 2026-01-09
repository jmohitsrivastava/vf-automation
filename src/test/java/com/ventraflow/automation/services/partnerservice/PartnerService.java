package com.ventraflow.automation.services.partnerservice;

import com.ventraflow.automation.base.BaseService;
import com.ventraflow.automation.models.partnersmodels.PartnerRequest;
import com.ventraflow.automation.utils.ConfigReader;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class PartnerService extends BaseService {

    private final String baseUrl = ConfigReader.get("base.url");

    public Response createPartner(String token, PartnerRequest partnerRequest) {
        String endpoint = baseUrl + "/v1/partners";

        return given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .body(partnerRequest)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    public Response deletePartner(String token, String partnerId) {
        String endpoint = baseUrl + "/v1/partners/" + partnerId;

        return given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .delete(endpoint)
                .then()
                .extract()
                .response();
    }

    // ✅ Get partner by ID
    public Response getPartner(String token, String partnerId) {
        String endpoint = baseUrl + "/v1/partners/" + partnerId;

        return given()
                .relaxedHTTPSValidation()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .log().all()
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .extract()
                .response();
    }

    public Response getAllPartners(String token) {
        String endpoint = baseUrl + "/v1/partners";
        return given()
                .relaxedHTTPSValidation()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .log().all()
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .extract()
                .response();
    }

    // ✅ Deactivate partner by ID
    public Response deactivatePartner(String token, String partnerId) {
        String endpoint = baseUrl + "/v1/partners/" + partnerId + "/deactivate";

        return given()
                .relaxedHTTPSValidation()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .log().all()
                .when()
                .post(endpoint)
                .then()
                .log().all()
                .extract()
                .response();
    }

    // ✅ Activate partner by ID
    public Response activatePartner(String token, String partnerId) {
        String endpoint = baseUrl + "/v1/partners/" + partnerId + "/activate";

        return given()
                .relaxedHTTPSValidation()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .log().all()
                .when()
                .post(endpoint)
                .then()
                .log().all()
                .extract()
                .response();
    }

}
