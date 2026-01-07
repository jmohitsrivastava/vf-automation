package com.ventraflow.automation.allure;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class AllureRestAssuredFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification response,
                           FilterContext ctx) {

        Allure.addAttachment(
                "Request",
                request.getMethod() + " " + request.getURI()
        );

        Response res = ctx.next(request, response);

        Allure.addAttachment(
                "Response",
                "application/json",
                res.getBody().asPrettyString()
        );

        return res;
    }
}
