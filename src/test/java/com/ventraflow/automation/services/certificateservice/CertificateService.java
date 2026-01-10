package com.ventraflow.automation.services.certificateservice;

import com.ventraflow.automation.base.BaseService;
import com.ventraflow.automation.utils.ConfigReader;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CertificateService extends BaseService {

    private final String baseUrl = ConfigReader.get("base.url");

    // ✅ Get all certificates
    public Response getAllCertificates(String token) {
        String endpoint = baseUrl + "/v1/certificates";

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

    // ✅ Get certificate by ID
    public Response getCertificateById(String token, String certificateId) {
        String endpoint = baseUrl + "/v1/certificates/" + certificateId;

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

    
}
