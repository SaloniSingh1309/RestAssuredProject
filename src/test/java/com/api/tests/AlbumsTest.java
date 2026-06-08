package com.api.tests;

import com.api.constants.ApiConstants;
import com.api.models.Album;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Test class covering CRUD operations on /albums endpoint
 */
@Epic("JSONPlaceholder API")
@Feature("Albums")
public class AlbumsTest extends BaseTest {

    // ─── GET ALL ALBUMS ────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get All Albums")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify GET /albums returns 100 albums")
    public void testGetAllAlbums() {
        log.info("🔵 TEST: Get all albums");

        List<Album> albums = given().spec(requestSpec)
                .when()
                .get(ApiConstants.ALBUMS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(100))
                .extract().jsonPath().getList("$", Album.class);

        assertThat(albums).hasSize(100);
        assertThat(albums).isNotEmpty();

        // FIX: Use element(0).satisfies() instead of get(0) to avoid IndexOutOfBoundsException
        assertThat(albums).element(0).satisfies(album -> {
            assertThat(album.getId()).isEqualTo(1);
            assertThat(album.getTitle()).isNotBlank();
        });

        log.info("✅ GET /albums returned {} albums", albums.size());
    }

    // ─── GET ALBUM BY ID ───────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Album by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /albums/{id} returns correct album")
    public void testGetAlbumById() {
        log.info("🔵 TEST: Get album by ID");

        Album album = given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_ALBUM_ID)
                .when()
                .get(ApiConstants.ALBUMS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(ApiConstants.DEFAULT_ALBUM_ID))
                .body("userId", notNullValue())
                .body("title", not(emptyOrNullString()))
                .extract().as(Album.class);

        assertThat(album.getId()).isEqualTo(ApiConstants.DEFAULT_ALBUM_ID);
        assertThat(album.getUserId()).isGreaterThan(0);

        log.info("✅ GET /albums/1 — Title: '{}'", album.getTitle());
    }

    // ─── GET ALBUMS BY USER ────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Albums by UserId")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /albums?userId=1 returns albums for that user")
    public void testGetAlbumsByUserId() {
        log.info("🔵 TEST: Get albums filtered by userId");

        int userId = ApiConstants.DEFAULT_USER_ID;

        List<Album> albums = given().spec(requestSpec)
                .queryParam(ApiConstants.PARAM_USER_ID, userId)
                .when()
                .get(ApiConstants.ALBUMS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .extract().jsonPath().getList("$", Album.class);

        assertThat(albums).isNotEmpty();
        assertThat(albums).allSatisfy(a -> assertThat(a.getUserId()).isEqualTo(userId));

        log.info("✅ GET /albums?userId={} returned {} albums", userId, albums.size());
    }

    // ─── GET PHOTOS FOR ALBUM ──────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Photos for Album")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /albums/{id}/photos returns photos for the album")
    public void testGetPhotosForAlbum() {
        log.info("🔵 TEST: Get photos for an album");

        given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_ALBUM_ID)
                .when()
                .get(ApiConstants.ALBUMS_ENDPOINT + "/{id}" + ApiConstants.PHOTOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .body("[0].albumId", equalTo(ApiConstants.DEFAULT_ALBUM_ID))
                .body("[0].url", not(emptyOrNullString()))
                .body("[0].thumbnailUrl", not(emptyOrNullString()));

        log.info("✅ GET /albums/1/photos — returned photos with valid URLs");
    }

    // ─── CREATE ALBUM ──────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Create a New Album")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify POST /albums creates a new album with status 201")
    public void testCreateAlbum() {
        log.info("🔵 TEST: Create a new album");

        Album newAlbum = Album.builder()
                .userId(1)
                .title("Automation Test Album")
                .build();

        Album created = given().spec(requestSpec)
                .body(newAlbum)
                .when()
                .post(ApiConstants.ALBUMS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_CREATED)
                .body("id", notNullValue())
                .body("title", equalTo(newAlbum.getTitle()))
                .body("userId", equalTo(newAlbum.getUserId()))
                .extract().as(Album.class);

        // FIX: Split isNotNull() and isGreaterThan(0) — never chain on Integer/int
        assertThat(created.getId()).isNotNull();
        assertThat(created.getId()).isGreaterThan(0);
        assertThat(created.getTitle()).isEqualTo(newAlbum.getTitle());

        log.info("✅ POST /albums — Created album ID: {}", created.getId());
    }

    // ─── UPDATE ALBUM ──────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Update an Album (PUT)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify PUT /albums/{id} updates album details")
    public void testUpdateAlbum() {
        log.info("🔵 TEST: Update an album via PUT");

        Album update = Album.builder()
                .id(1)
                .userId(1)
                .title("Updated Album Title")
                .build();

        given().spec(requestSpec)
                .pathParam("id", 1)
                .body(update)
                .when()
                .put(ApiConstants.ALBUMS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("title", equalTo(update.getTitle()));

        log.info("✅ PUT /albums/1 — updated successfully");
    }

    // ─── DELETE ALBUM ──────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Delete an Album")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify DELETE /albums/{id} returns 200")
    public void testDeleteAlbum() {
        log.info("🔵 TEST: Delete an album");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .when()
                .delete(ApiConstants.ALBUMS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK);

        log.info("✅ DELETE /albums/1 — deleted successfully");
    }
}
