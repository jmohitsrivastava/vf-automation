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

    // ✅ Add this to fetch a partner by ID
    public Response getPartner(String token, String partnerId) {
        String endpoint = baseUrl + "/v1/partners/" + partnerId;

        return given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    public Response getAllPartners(String token) {
        String endpoint = baseUrl + "/v1/partners"; // define karlo
        return given()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

}
