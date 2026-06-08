package com.api.utils;

import com.api.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Builds shared RestAssured Request &amp; Response specifications.
 */
public class RequestSpecificationUtil {

    private static final Logger log = LogManager.getLogger(RequestSpecificationUtil.class);
    private static final ConfigReader config = ConfigReader.getInstance();

    private RequestSpecificationUtil() {}

    /**
     * Default request specification — used by all tests.
     */
    public static RequestSpecification getDefaultRequestSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json")
                .addFilter(new AllureRestAssured());

        if (config.isRequestLoggingEnabled()) {
            builder.addFilter(new RequestLoggingFilter(LogDetail.ALL));
        }
        if (config.isResponseLoggingEnabled()) {
            builder.addFilter(new ResponseLoggingFilter(LogDetail.ALL));
        }

        log.debug("Built default RequestSpec with base URI: {}", config.getBaseUrl());
        return builder.build();
    }

    /**
     * Default response specification — validates 200 status and JSON content type.
     */
    public static ResponseSpecification getDefaultResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .build();
    }

    /**
     * Response spec that accepts any 2xx status code.
     */
    public static ResponseSpecification get2xxResponseSpec() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .build();
    }
}
