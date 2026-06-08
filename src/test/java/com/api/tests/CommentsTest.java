package com.api.tests;

import com.api.constants.ApiConstants;
import com.api.models.Comment;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Test class covering CRUD operations on /comments endpoint
 */
@Epic("JSONPlaceholder API")
@Feature("Comments")
public class CommentsTest extends BaseTest {

    // ─── GET ALL COMMENTS ──────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get All Comments")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify GET /comments returns 500 comments")
    public void testGetAllComments() {
        log.info("🔵 TEST: Get all comments");

        Response response = given().spec(requestSpec)
                .when()
                .get(ApiConstants.COMMENTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .contentType(containsString("application/json"))
                .body("$", hasSize(500))
                .extract().response();

        List<Comment> comments = response.jsonPath().getList("$", Comment.class);

        assertThat(comments).hasSize(500);

        // FIX: Use element(0).satisfies() instead of get(0) to avoid IndexOutOfBoundsException
        assertThat(comments).element(0).satisfies(comment -> {
            assertThat(comment.getId()).isEqualTo(1);
            assertThat(comment.getEmail()).contains("@");
        });

        log.info("✅ GET /comments returned {} comments", comments.size());
    }

    // ─── GET COMMENT BY ID ─────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Comment by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /comments/{id} returns the correct comment")
    public void testGetCommentById() {
        log.info("🔵 TEST: Get comment by ID");

        Comment comment = given().spec(requestSpec)
                .pathParam("id", 1)
                .when()
                .get(ApiConstants.COMMENTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(1))
                .body("postId", notNullValue())
                .body("name", not(emptyOrNullString()))
                .body("email", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()))
                .extract().as(Comment.class);

        assertThat(comment.getId()).isEqualTo(1);
        assertThat(comment.getEmail()).contains("@");

        log.info("✅ GET /comments/1 — Email: '{}'", comment.getEmail());
    }

    // ─── GET COMMENTS BY POST ID ───────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Comments by PostId")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /comments?postId=1 returns comments for the given post")
    public void testGetCommentsByPostId() {
        log.info("🔵 TEST: Filter comments by postId");

        int postId = ApiConstants.DEFAULT_POST_ID;

        List<Comment> comments = given().spec(requestSpec)
                .queryParam(ApiConstants.PARAM_POST_ID, postId)
                .when()
                .get(ApiConstants.COMMENTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .extract().jsonPath().getList("$", Comment.class);

        assertThat(comments).isNotEmpty();
        assertThat(comments).allSatisfy(c -> {
            assertThat(c.getPostId()).isEqualTo(postId);
            assertThat(c.getEmail()).contains("@");
        });

        log.info("✅ GET /comments?postId={} returned {} comments", postId, comments.size());
    }

    // ─── CREATE COMMENT ────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Create a New Comment")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify POST /comments creates a comment with status 201")
    public void testCreateComment() {
        log.info("🔵 TEST: Create a new comment");

        Comment newComment = Comment.builder()
                .postId(1)
                .name("Automation Tester")
                .email("tester@automation.com")
                .body("This is an automated comment created by RestAssured")
                .build();

        Comment created = given().spec(requestSpec)
                .body(newComment)
                .when()
                .post(ApiConstants.COMMENTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_CREATED)
                .body("id", notNullValue())
                .body("name", equalTo(newComment.getName()))
                .body("email", equalTo(newComment.getEmail()))
                .body("postId", equalTo(newComment.getPostId()))
                .extract().as(Comment.class);

        // FIX: Split isNotNull() and isGreaterThan(0) — never chain on Integer/int
        assertThat(created.getId()).isNotNull();
        assertThat(created.getId()).isGreaterThan(0);
        assertThat(created.getEmail()).isEqualTo(newComment.getEmail());

        log.info("✅ POST /comments — Created comment ID: {}", created.getId());
    }

    // ─── UPDATE COMMENT (PUT) ──────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Update a Comment (PUT)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify PUT /comments/{id} updates a comment")
    public void testUpdateComment() {
        log.info("🔵 TEST: Update a comment via PUT");

        Comment updated = Comment.builder()
                .id(1)
                .postId(1)
                .name("Updated Name")
                .email("updated@test.com")
                .body("Updated comment body")
                .build();

        given().spec(requestSpec)
                .pathParam("id", 1)
                .body(updated)
                .when()
                .put(ApiConstants.COMMENTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("name", equalTo(updated.getName()))
                .body("email", equalTo(updated.getEmail()));

        log.info("✅ PUT /comments/1 — updated successfully");
    }

    // ─── DELETE COMMENT ────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Delete a Comment")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify DELETE /comments/{id} returns 200")
    public void testDeleteComment() {
        log.info("🔵 TEST: Delete a comment");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .when()
                .delete(ApiConstants.COMMENTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK);

        log.info("✅ DELETE /comments/1 — deleted successfully");
    }

    // ─── EMAIL FORMAT VALIDATION ───────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Validate Email Format in Comments")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify all comments have a valid email format")
    public void testCommentEmailFormat() {
        log.info("🔵 TEST: Validate email format in comment objects");

        List<Comment> comments = given().spec(requestSpec)
                .when()
                .get(ApiConstants.COMMENTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .extract().jsonPath().getList("$", Comment.class);

        assertThat(comments)
                .isNotEmpty()
                .allSatisfy(c -> assertThat(c.getEmail())
                        .isNotBlank()
                        .matches(".*@.*\\..*"));

        log.info("✅ All {} comments have valid email format", comments.size());
    }
}
