package com.ventraflow.automation.base;

import com.ventraflow.automation.utils.ConfigReader;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class BaseService {

    static {
        RestAssured.useRelaxedHTTPSValidation();
    }

    protected Response post(String endpoint, Object body) {

        Response response = RestAssured
                .given()
                .relaxedHTTPSValidation()
                .baseUri(ConfigReader.get("base.url"))
                .contentType(ContentType.JSON)
                .body(body)
                .log().all()
                .when()
                .post(endpoint)
                .then()
                .log().all()
                .extract()
                .response();

        attachAllure("POST " + endpoint, response);
        return response;
    }

    protected Response get(String endpoint, String token) {

        Response response = RestAssured
                .given()
                .relaxedHTTPSValidation()
                .baseUri(ConfigReader.get("base.url"))
                .header("Authorization", "Bearer " + token)
                .log().all()
                .when()
                .get(endpoint)
                .then()
                .log().all()
                .extract()
                .response();

        attachAllure("GET " + endpoint, response);
        return response;
    }

    private void attachAllure(String name, Response response) {
        Allure.addAttachment(name + " - Status",
                String.valueOf(response.getStatusCode()));

        Allure.addAttachment(name + " - Response",
                "application/json",
                response.getBody().asPrettyString(),
                ".json");
    }
}
