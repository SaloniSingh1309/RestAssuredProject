package com.api.tests;

import com.api.constants.ApiConstants;
import com.api.models.User;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Test class covering CRUD operations on /users endpoint
 */
@Epic("JSONPlaceholder API")
@Feature("Users")
public class UsersTest extends BaseTest {

    // ─── GET ALL USERS ─────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get All Users")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify GET /users returns 10 users")
    public void testGetAllUsers() {
        log.info("🔵 TEST: Get all users");

        List<User> users = given().spec(requestSpec)
                .when()
                .get(ApiConstants.USERS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(10))
                .extract().jsonPath().getList("$", User.class);

        assertThat(users).hasSize(10);

        // FIX: Use element(0).satisfies() instead of get(0) to avoid IndexOutOfBoundsException
        assertThat(users).element(0).satisfies(user -> {
            assertThat(user.getId()).isEqualTo(1);
            assertThat(user.getName()).isNotBlank();
            assertThat(user.getEmail()).contains("@");
        });

        log.info("✅ GET /users returned {} users", users.size());
    }

    // ─── GET USER BY ID ────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get User by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /users/{id} returns correct user with nested objects")
    public void testGetUserById() {
        log.info("🔵 TEST: Get user by ID");

        User user = given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_USER_ID)
                .when()
                .get(ApiConstants.USERS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(ApiConstants.DEFAULT_USER_ID))
                .body("name", not(emptyOrNullString()))
                .body("username", not(emptyOrNullString()))
                .body("email", not(emptyOrNullString()))
                .body("address.city", not(emptyOrNullString()))
                .body("address.geo.lat", not(emptyOrNullString()))
                .body("company.name", not(emptyOrNullString()))
                .extract().as(User.class);

        assertThat(user.getId()).isEqualTo(ApiConstants.DEFAULT_USER_ID);
        assertThat(user.getEmail()).contains("@");
        assertThat(user.getAddress()).isNotNull();
        assertThat(user.getAddress().getCity()).isNotBlank();
        assertThat(user.getAddress().getGeo()).isNotNull();
        assertThat(user.getCompany()).isNotNull();
        assertThat(user.getCompany().getName()).isNotBlank();

        log.info("✅ GET /users/1 — Name: '{}', City: '{}'",
                user.getName(), user.getAddress().getCity());
    }

    // ─── GET USER BY USERNAME ──────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Users by Username")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /users?username=Bret returns that specific user")
    public void testGetUserByUsername() {
        log.info("🔵 TEST: Filter users by username");

        List<User> users = given().spec(requestSpec)
                .queryParam("username", "Bret")
                .when()
                .get(ApiConstants.USERS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(1))
                .body("[0].username", equalTo("Bret"))
                .extract().jsonPath().getList("$", User.class);

        assertThat(users).hasSize(1);

        // FIX: Use element(0).satisfies() instead of get(0) to avoid IndexOutOfBoundsException
        assertThat(users).element(0).satisfies(user ->
                assertThat(user.getUsername()).isEqualTo("Bret")
        );

        log.info("✅ GET /users?username=Bret — found user: '{}'", users.get(0).getUsername());
    }

    // ─── CREATE USER ───────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Create a New User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify POST /users creates a user with status 201")
    public void testCreateUser() {
        log.info("🔵 TEST: Create a new user");

        User.Address address = new User.Address(
                "Test Street", "Suite 101", "Automation City", "12345",
                new User.Address.Geo("0.0", "0.0")
        );

        User.Company company = new User.Company(
                "Automation Corp", "Testing Everything", "api qa automation"
        );

        User newUser = User.builder()
                .name("John Tester")
                .username("johntester")
                .email("john.tester@automation.com")
                .phone("1-800-TEST")
                .website("automation.io")
                .address(address)
                .company(company)
                .build();

        User created = given().spec(requestSpec)
                .body(newUser)
                .when()
                .post(ApiConstants.USERS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_CREATED)
                .body("id", notNullValue())
                .body("name", equalTo(newUser.getName()))
                .body("email", equalTo(newUser.getEmail()))
                .extract().as(User.class);

        // FIX: Split isNotNull() and isGreaterThan(0) — never chain on Integer/int
        assertThat(created.getId()).isNotNull();
        assertThat(created.getId()).isGreaterThan(0);
        assertThat(created.getName()).isEqualTo(newUser.getName());
        assertThat(created.getEmail()).isEqualTo(newUser.getEmail());

        log.info("✅ POST /users — Created user ID: {}", created.getId());
    }

    // ─── UPDATE USER (PUT) ─────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Update a User (PUT)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify PUT /users/{id} updates user details")
    public void testUpdateUser() {
        log.info("🔵 TEST: Update a user via PUT");

        User updateUser = User.builder()
                .id(1)
                .name("Updated Name")
                .username("updated_user")
                .email("updated@test.com")
                .phone("999-999-9999")
                .website("updated.com")
                .build();

        given().spec(requestSpec)
                .pathParam("id", 1)
                .body(updateUser)
                .when()
                .put(ApiConstants.USERS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("name", equalTo(updateUser.getName()))
                .body("email", equalTo(updateUser.getEmail()));

        log.info("✅ PUT /users/1 — updated successfully");
    }

    // ─── PATCH USER ────────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Patch a User (PATCH)")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify PATCH /users/{id} partially updates a user")
    public void testPatchUser() {
        log.info("🔵 TEST: Patch user email via PATCH");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .body("{ \"email\": \"patched@test.com\" }")
                .when()
                .patch(ApiConstants.USERS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("email", equalTo("patched@test.com"));

        log.info("✅ PATCH /users/1 — email patched successfully");
    }

    // ─── DELETE USER ───────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Delete a User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify DELETE /users/{id} returns 200")
    public void testDeleteUser() {
        log.info("🔵 TEST: Delete a user");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .when()
                .delete(ApiConstants.USERS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK);

        log.info("✅ DELETE /users/1 — deleted successfully");
    }

    // ─── NESTED OBJECT VALIDATION ──────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Validate User Nested Objects")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify all users have valid address and company nested objects")
    public void testUserNestedObjects() {
        log.info("🔵 TEST: Validate nested objects for all users");

        List<User> users = given().spec(requestSpec)
                .when()
                .get(ApiConstants.USERS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .extract().jsonPath().getList("$", User.class);

        assertThat(users).allSatisfy(u -> {
            assertThat(u.getAddress()).isNotNull();
            assertThat(u.getAddress().getCity()).isNotBlank();
            assertThat(u.getAddress().getGeo()).isNotNull();
            assertThat(u.getCompany()).isNotNull();
            assertThat(u.getCompany().getName()).isNotBlank();
        });

        log.info("✅ All {} users have valid nested address and company objects", users.size());
    }

    // ─── GET POSTS FOR USER ────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Posts for a User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /users/{id}/posts returns posts for that user")
    public void testGetPostsForUser() {
        log.info("🔵 TEST: Get posts for a specific user");

        given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_USER_ID)
                .when()
                .get(ApiConstants.USERS_ENDPOINT + "/{id}" + ApiConstants.POSTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].userId", equalTo(ApiConstants.DEFAULT_USER_ID));

        log.info("✅ GET /users/1/posts — returned posts successfully");
    }

    // ─── GET TODOS FOR USER ────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Todos for a User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /users/{id}/todos returns todos for that user")
    public void testGetTodosForUser() {
        log.info("🔵 TEST: Get todos for a specific user");

        given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_USER_ID)
                .when()
                .get(ApiConstants.USERS_ENDPOINT + "/{id}" + ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].userId", equalTo(ApiConstants.DEFAULT_USER_ID));

        log.info("✅ GET /users/1/todos — returned todos successfully");
    }
}
