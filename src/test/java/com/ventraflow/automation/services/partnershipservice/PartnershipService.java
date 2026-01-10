package com.ventraflow.automation.services.partnershipservice;

import com.ventraflow.automation.base.BaseService;
import com.ventraflow.automation.utils.ConfigReader;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class PartnershipService extends BaseService {

    private final String baseUrl = ConfigReader.get("base.url");

    // ✅ Get all partnerships with query parameters (status, page, limit)
    public Response getAllPartnerships(String token, String status, Integer page, Integer limit) {
        String endpoint = baseUrl + "/v1/partnerships";

        var requestSpec = given()
                .relaxedHTTPSValidation()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json");

        // Add query parameters if provided
        if (status != null && !status.isEmpty()) {
            requestSpec = requestSpec.queryParam("status", status);
        }
        if (page != null) {
            requestSpec = requestSpec.queryParam("page", page);
        }
        if (limit != null) {
            requestSpec = requestSpec.queryParam("limit", limit);
        }

        return requestSpec
                .log().all()
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .extract()
                .response();
    }

    // ✅ Get all partnerships without query parameters (default)
    public Response getAllPartnerships(String token) {
        return getAllPartnerships(token, null, null, null);
    }
}
