package com.ventraflow.automation.base;

import com.ventraflow.automation.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class BaseService {

    static {
        // 🔥 MOST IMPORTANT
        RestAssured.useRelaxedHTTPSValidation();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected Response post(String endpoint, Object body) {
        return RestAssured
                .given()
                .relaxedHTTPSValidation()   // 🔥 AGAIN (important)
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
    }
}
