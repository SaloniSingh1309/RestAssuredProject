package com.api.constants;

/**
 * API Constants for JSONPlaceholder endpoints and status codes
 */
public class ApiConstants {

    private ApiConstants() {
        // Utility class — no instantiation
    }

    // ─── Endpoints ────────────────────────────────────────────────────────────────
    public static final String POSTS_ENDPOINT    = "/posts";
    public static final String COMMENTS_ENDPOINT = "/comments";
    public static final String ALBUMS_ENDPOINT   = "/albums";
    public static final String PHOTOS_ENDPOINT   = "/photos";
    public static final String TODOS_ENDPOINT    = "/todos";
    public static final String USERS_ENDPOINT    = "/users";

    // ─── HTTP Status Codes ────────────────────────────────────────────────────────
    public static final int STATUS_OK         = 200;
    public static final int STATUS_CREATED    = 201;
    public static final int STATUS_NO_CONTENT = 204;
    public static final int STATUS_NOT_FOUND  = 404;
    public static final int STATUS_BAD_REQUEST = 400;
    public static final int STATUS_SERVER_ERROR = 500;

    // ─── Content Types ────────────────────────────────────────────────────────────
    public static final String CONTENT_TYPE_JSON = "application/json; charset=utf-8";
    public static final String ACCEPT_JSON       = "application/json";

    // ─── Common JSON Keys ─────────────────────────────────────────────────────────
    public static final String KEY_ID      = "id";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_TITLE   = "title";
    public static final String KEY_BODY    = "body";
    public static final String KEY_EMAIL   = "email";
    public static final String KEY_NAME    = "name";

    // ─── Query Params ─────────────────────────────────────────────────────────────
    public static final String PARAM_USER_ID  = "userId";
    public static final String PARAM_POST_ID  = "postId";
    public static final String PARAM_ALBUM_ID = "albumId";

    // ─── Test Data ────────────────────────────────────────────────────────────────
    public static final int DEFAULT_POST_ID  = 1;
    public static final int DEFAULT_USER_ID  = 1;
    public static final int DEFAULT_ALBUM_ID = 1;
    public static final int DEFAULT_TODO_ID  = 1;
}
