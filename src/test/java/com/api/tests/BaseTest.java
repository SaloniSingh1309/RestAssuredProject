package com.api.tests;

import com.api.utils.RequestSpecificationUtil;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.AfterSuite;

import static io.restassured.RestAssured.given;

/**
 * BaseTest — sets up global RestAssured configuration shared by all test classes.
 */
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        log.info("========================================");
        log.info("  JSONPlaceholder API Test Suite — START");
        log.info("========================================");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @BeforeClass(alwaysRun = true)
    public void setup() {
        requestSpec  = RequestSpecificationUtil.getDefaultRequestSpec();
        responseSpec = RequestSpecificationUtil.getDefaultResponseSpec();
        log.info("🔧 RequestSpec initialised for: {}", getClass().getSimpleName());
    }

    @AfterSuite(alwaysRun = true)
    public void globalTeardown() {
        log.info("========================================");
        log.info("  JSONPlaceholder API Test Suite — END");
        log.info("========================================");
    }

    // ─── Convenience Methods ─────────────────────────────────────────────────────

    /**
     * Returns a pre-configured RequestSpecification ready for use.
     */
    protected io.restassured.specification.RequestSender request() {
        return given().spec(requestSpec);
    }
}
