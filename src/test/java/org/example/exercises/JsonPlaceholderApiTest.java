package org.example.exercises;

import org.example.base.BaseApiTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class JsonPlaceholderApiTest extends BaseApiTest {

    @Test
    void shouldGetPostById_happyPath() {
        given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json"))
                .body("id", equalTo(1))
                .body("userId", notNullValue())
                .body("title", not(isEmptyOrNullString()));
    }

    @Test
    void shouldLimitResultsTo5Items() {
        given()
                .queryParam("_limit", 5)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json"))
                .body("$", hasSize(5))
                .body("id", everyItem(notNullValue()))
                .body("userId", everyItem(greaterThan(0)));
    }

    @Test
    void getPosts_whenFilteredByUserId_returnsOnlyMatchingResults() {
        given()
                .queryParam("userId", 1)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("userId", everyItem(equalTo(1)));
    }

    @Test
    void getPosts_whenLimitedToThree_validatesIdsAndUserIds() {
        given()
                .queryParam("_limit", 3)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("$", hasSize(3))
                .body("id", everyItem(notNullValue()))
                .body("userId", everyItem(greaterThan(0)));
    }

    @Test
    void getPostById_whenExists_validatesResponseStructure() {
        given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", not(isEmptyOrNullString()))
                .body("userId", greaterThan(0));
    }

    @Test
    void getPostById_whenNotExists_returns404() {
        given()
                .when()
                .get("/posts/999999")
                .then()
                .statusCode(404);
    }

    @Test
    void getCommentsForPost_validatesListAndEmails() {
        given()
                .when()
                .get("/posts/1/comments")
                .then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("postId", everyItem(equalTo(1)))
                .body("email", everyItem(containsString("@")));
    }

    @Test
    void getPosts_whenFilteredAndLimited_validatesCombinedConstraints() {
        given()
                .queryParam("userId", 1)
                .queryParam("_limit", 5)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("$", hasSize(5))
                .body("userId", everyItem(equalTo(1)))
                .body("id", everyItem(notNullValue()));
    }
}
