package com.api.tests;

import com.api.constants.ApiConstants;
import com.api.models.Todo;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import java.util.List;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Test class covering CRUD operations on /todos endpoint
 */
@Epic("JSONPlaceholder API")
@Feature("Todos")
public class TodosTest extends BaseTest {

    // ─── GET ALL TODOS ─────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"})
    @Story("Get All Todos")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify GET /todos returns 200 todo items")
    public void testGetAllTodos() {
        log.info("🔵 TEST: Get all todos");

        List<Todo> todos = given().spec(requestSpec)
                .when()
                .get(ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(200))
                .extract().jsonPath().getList("$", Todo.class);

        assertThat(todos).hasSize(200);

        // FIX: Use element(0).satisfies() instead of get(0) to avoid IndexOutOfBoundsException
        assertThat(todos).element(0).satisfies(todo -> {
            assertThat(todo.getId()).isEqualTo(1);
            assertThat(todo.getTitle()).isNotBlank();
            assertThat(todo.getCompleted()).isNotNull();
        });

        log.info("✅ GET /todos returned {} todos", todos.size());
    }

    // ─── GET TODO BY ID ────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Get Todo by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify GET /todos/{id} returns the correct todo")
    public void testGetTodoById() {
        log.info("🔵 TEST: Get todo by ID");

        Todo todo = given().spec(requestSpec)
                .pathParam("id", ApiConstants.DEFAULT_TODO_ID)
                .when()
                .get(ApiConstants.TODOS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(ApiConstants.DEFAULT_TODO_ID))
                .body("title", not(emptyOrNullString()))
                .body("completed", notNullValue())
                .extract().as(Todo.class);

        assertThat(todo.getId()).isEqualTo(ApiConstants.DEFAULT_TODO_ID);
        assertThat(todo.getTitle()).isNotBlank();
        assertThat(todo.getCompleted()).isNotNull();

        log.info("✅ GET /todos/1 — Title: '{}', Completed: {}", todo.getTitle(), todo.getCompleted());
    }

    // ─── GET COMPLETED TODOS ───────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Completed Todos")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /todos?completed=true returns only completed todos")
    public void testGetCompletedTodos() {
        log.info("🔵 TEST: Filter completed todos");

        List<Todo> todos = given().spec(requestSpec)
                .queryParam("completed", true)
                .when()
                .get(ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .extract().jsonPath().getList("$", Todo.class);

        assertThat(todos).isNotEmpty();
        assertThat(todos).allSatisfy(t -> assertThat(t.getCompleted()).isTrue());

        log.info("✅ GET /todos?completed=true — returned {} completed todos", todos.size());
    }

    // ─── GET INCOMPLETE TODOS ──────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Incomplete Todos")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /todos?completed=false returns only incomplete todos")
    public void testGetIncompleteTodos() {
        log.info("🔵 TEST: Filter incomplete todos");

        List<Todo> todos = given().spec(requestSpec)
                .queryParam("completed", false)
                .when()
                .get(ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("$", hasSize(greaterThan(0)))
                .extract().jsonPath().getList("$", Todo.class);

        assertThat(todos).isNotEmpty();
        assertThat(todos).allSatisfy(t -> assertThat(t.getCompleted()).isFalse());

        log.info("✅ GET /todos?completed=false — returned {} incomplete todos", todos.size());
    }

    // ─── GET TODOS BY USER ─────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Filter Todos by UserId")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /todos?userId=1 returns todos for that user")
    public void testGetTodosByUserId() {
        log.info("🔵 TEST: Get todos by userId");

        int userId = ApiConstants.DEFAULT_USER_ID;

        List<Todo> todos = given().spec(requestSpec)
                .queryParam(ApiConstants.PARAM_USER_ID, userId)
                .when()
                .get(ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .extract().jsonPath().getList("$", Todo.class);

        assertThat(todos).isNotEmpty();
        assertThat(todos).allSatisfy(t -> assertThat(t.getUserId()).isEqualTo(userId));

        long completedCount = todos.stream().filter(Todo::getCompleted).count();
        log.info("✅ User {} has {} todos ({} completed)", userId, todos.size(), completedCount);
    }

    // ─── CREATE TODO ───────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Create a New Todo")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify POST /todos creates a todo with status 201")
    public void testCreateTodo() {
        log.info("🔵 TEST: Create a new todo");

        Todo newTodo = Todo.builder()
                .userId(1)
                .title("Automate API Tests")
                .completed(false)
                .build();

        Todo created = given().spec(requestSpec)
                .body(newTodo)
                .when()
                .post(ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_CREATED)
                .body("id", notNullValue())
                .body("title", equalTo(newTodo.getTitle()))
                .body("completed", equalTo(newTodo.getCompleted()))
                .extract().as(Todo.class);

        // FIX: Split isNotNull() and isGreaterThan(0) — never chain on Integer/int
        assertThat(created.getId()).isNotNull();
        assertThat(created.getId()).isGreaterThan(0);
        assertThat(created.getCompleted()).isFalse();

        log.info("✅ POST /todos — Created todo ID: {}", created.getId());
    }

    // ─── MARK TODO COMPLETE (PATCH) ────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Mark Todo as Complete (PATCH)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify PATCH /todos/{id} marks a todo as completed")
    public void testMarkTodoComplete() {
        log.info("🔵 TEST: Mark a todo as complete via PATCH");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .body("{ \"completed\": true }")
                .when()
                .patch(ApiConstants.TODOS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("completed", equalTo(true));

        log.info("✅ PATCH /todos/1 — marked as complete");
    }

    // ─── DELETE TODO ───────────────────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Delete a Todo")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify DELETE /todos/{id} returns 200")
    public void testDeleteTodo() {
        log.info("🔵 TEST: Delete a todo");

        given().spec(requestSpec)
                .pathParam("id", 1)
                .when()
                .delete(ApiConstants.TODOS_ENDPOINT + "/{id}")
                .then()
                .statusCode(ApiConstants.STATUS_OK);

        log.info("✅ DELETE /todos/1 — deleted successfully");
    }

    // ─── BOOLEAN FIELD VALIDATION ──────────────────────────────────────────────

    @Test(groups = {"regression"})
    @Story("Validate Completed Field is Boolean")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify all todos have 'completed' as a boolean value")
    public void testCompletedFieldIsBoolean() {
        log.info("🔵 TEST: Validate 'completed' field type for all todos");

        List<Todo> todos = given().spec(requestSpec)
                .when()
                .get(ApiConstants.TODOS_ENDPOINT)
                .then()
                .statusCode(ApiConstants.STATUS_OK)
                .extract().jsonPath().getList("$", Todo.class);

        assertThat(todos).allSatisfy(t -> assertThat(t.getCompleted()).isNotNull());

        List<Todo> completed  = todos.stream().filter(Todo::getCompleted).collect(Collectors.toList());
        List<Todo> incomplete = todos.stream().filter(t -> !t.getCompleted()).collect(Collectors.toList());

        log.info("✅ All todos have valid boolean 'completed': {} done, {} pending",
                completed.size(), incomplete.size());
    }
}
