package com.api.tests;

import com.api.constants.ApiConstants;
import com.api.models.Post;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Test class covering all CRUD operations on /posts endpoint
 */
@Epic("JSONPlaceholder API")
@Feature("Posts")
public class PostsTest extends BaseTest {

    // ─── GET ALL POSTS ─────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get All Posts")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify GET /posts returns 100 posts with status 200")
    public void testGetAllPosts() {
        log.info("🔵 TEST: Get all posts");

        Response response = given().spec(requestSpec)
                .when()
                .get(ApiConstants.POSTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .contentType(containsString("application/json"))
                .body("$", hasSize(100))
                .extract().response();

        List<Post> posts = response.jsonPath().getList("$", Post.class);

        assertThat(posts).isNotNull().hasSize(100);

        // FIX: Use element(0).satisfies() instead of get(0) to avoid IndexOutOfBoundsException
        assertThat(posts).element(0).satisfies(post -> {
            assertThat(post.getId()).isEqualTo(1);
            assertThat(post.getUserId()).isNotNull();
            assertThat(post.getTitle()).isNotBlank();
            assertThat(post.getBody()).isNotBlank();
        });

        log.info("✅ GET /posts returned {} posts", posts.size());
    }

    // ─── GET POST BY ID ─────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get Post by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /posts/{id} returns correct post")
    public void testGetPostById() {
        log.info("🔵 TEST: Get post by ID");

        int postId = ApiConstants.DEFAULT_POST_ID;

        Post post = given().spec(requestSpec)
                .pathParam("id", postId)
                .when()
                .get(ApiConstants.POSTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(postId))
                .body("userId", notNullValue())
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()))
                .extract().as(Post.class);

        assertThat(post.getId()).isEqualTo(postId);
        // FIX: isGreaterThan(0) is consistent with the project-wide fix pattern
        assertThat(post.getUserId()).isGreaterThan(0);
        assertThat(post.getTitle()).isNotBlank();
        assertThat(post.getBody()).isNotBlank();

        log.info("✅ GET /posts/{} — Title: '{}'", postId, post.getTitle());
    }

    // ─── GET POST - NOT FOUND ──────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Post by Invalid ID")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /posts/{id} returns 404 for non-existent post")
    public void testGetPostByInvalidId() {
        log.info("🔵 TEST: Get post with invalid ID (404)");

        given().spec(requestSpec)
                .pathParam("id", 9999)
                .when()
                .get(ApiConstants.POSTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_NOT_FOUND);

        log.info("✅ GET /posts/9999 correctly returned 404");
    }

    // ─── GET POSTS BY USER ─────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Posts by UserId")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /posts?userId=1 returns posts for that user")
    public void testGetPostsByUserId() {
        log.info("🔵 TEST: Get posts filtered by userId");

        int userId = ApiConstants.DEFAULT_USER_ID;

        List<Post> posts = given().spec(requestSpec)
                .queryParam(ApiConstants.PARAM_USER_ID, userId)
                .when()
                .get(ApiConstants.POSTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .extract().jsonPath().getList("$", Post.class);

        assertThat(posts).isNotEmpty();
        assertThat(posts).allSatisfy(p -> assertThat(p.getUserId()).isEqualTo(userId));

        log.info("✅ GET /posts?userId={} — returned {} posts", userId, posts.size());
    }

    // ─── CREATE POST ───────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Create a New Post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify POST /posts creates a new post and returns 201")
    public void testCreatePost() {
        log.info("🔵 TEST: Create a new post");

        Post newPost = Post.builder()
                .userId(1)
                .title("Automated Test Post")
                .body("This post was created by RestAssured automation")
                .build();

        Post createdPost = given().spec(requestSpec)
                .body(newPost)
                .when()
                .post(ApiConstants.POSTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_CREATED)
                .body("id", notNullValue())
                .body("title", equalTo(newPost.getTitle()))
                .body("body", equalTo(newPost.getBody()))
                .body("userId", equalTo(newPost.getUserId()))
                .extract().as(Post.class);

        // FIX: Split isNotNull() and isGreaterThan(0) — never chain on Integer/int
        assertThat(createdPost.getId()).isNotNull();
        assertThat(createdPost.getId()).isGreaterThan(0);
        assertThat(createdPost.getTitle()).isEqualTo(newPost.getTitle());
        assertThat(createdPost.getUserId()).isEqualTo(newPost.getUserId());

        log.info("✅ POST /posts — Created post with ID: {}", createdPost.getId());
    }

    // ─── UPDATE POST (PUT) ─────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Update a Post (PUT)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify PUT /posts/{id} fully updates a post and returns 200")
    public void testUpdatePostWithPut() {
        log.info("🔵 TEST: Update a post using PUT");

        Post updatedPost = Post.builder()
                .id(1)
                .userId(1)
                .title("Updated Title via PUT")
                .body("Updated body content via PUT request")
                .build();

        Post response = given().spec(requestSpec)
                .pathParam("id", 1)
                .body(updatedPost)
                .when()
                .put(ApiConstants.POSTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(1))
                .body("title", equalTo(updatedPost.getTitle()))
                .body("body", equalTo(updatedPost.getBody()))
                .extract().as(Post.class);

        assertThat(response.getTitle()).isEqualTo(updatedPost.getTitle());
        assertThat(response.getBody()).isEqualTo(updatedPost.getBody());

        log.info("✅ PUT /posts/1 — Updated title: '{}'", response.getTitle());
    }

    // ─── PARTIAL UPDATE (PATCH) ────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Patch a Post (PATCH)")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify PATCH /posts/{id} partially updates a post")
    public void testPatchPost() {
        log.info("🔵 TEST: Partial update of a post using PATCH");

        String patchBody = "{ \"title\": \"Patched Title\" }";

        given().spec(requestSpec)
                .pathParam("id", 1)
                .body(patchBody)
                .when()
                .patch(ApiConstants.POSTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(1))
                .body("title", equalTo("Patched Title"));

        log.info("✅ PATCH /posts/1 — title patched successfully");
    }

    // ─── DELETE POST ───────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Delete a Post")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify DELETE /posts/{id} returns 200")
    public void testDeletePost() {
        log.info("🔵 TEST: Delete a post");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .when()
                .delete(ApiConstants.POSTS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK);

        log.info("✅ DELETE /posts/1 — deleted successfully");
    }

    // ─── GET COMMENTS FOR POST ─────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Comments for a Post")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /posts/{id}/comments returns comments for the post")
    public void testGetCommentsForPost() {
        log.info("🔵 TEST: Get comments for a specific post");

        given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_POST_ID)
                .when()
                .get(ApiConstants.POSTS_ENDPOINT + "/{id}" + ApiConstants.COMMENTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].postId", equalTo(ApiConstants.DEFAULT_POST_ID))
                .body("[0].email", not(emptyOrNullString()));

        log.info("✅ GET /posts/1/comments — returned comments with valid email fields");
    }

    // ─── RESPONSE TIME VALIDATION ──────────────────────────────────────────────

    @Test(groups = {"performance"})
    @Story("Response Time Check")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify GET /posts responds within 3000ms")
    public void testResponseTime() {
        log.info("🔵 TEST: Validate response time for GET /posts");

        given().spec(requestSpec)
                .when()
                .get(ApiConstants.POSTS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .time(lessThan(3000L));

        log.info("✅ GET /posts response time is within 3000ms");
    }
}
