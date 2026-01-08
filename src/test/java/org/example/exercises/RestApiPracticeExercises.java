package org.example.exercises;

import com.fasterxml.jackson.databind.introspect.TypeResolutionContext;
import org.example.base.BaseApiTest;
import org.example.model.PostResponse;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class RestApiPracticeExercises extends BaseApiTest {

    @Test
    void getPostById_whenExists_validatesMainFields() {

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
        // GET /posts/999999
        // Assert 404
        // No body assertions
        given()
                .when()
                .get("/posts/999999")
                .then()
                .statusCode(404);
    }

    @Test
    void getPosts_whenLimitedToFive_validatesSizeAndIds() {
        // GET /posts?_limit=5
        // Assert 200
        // Assert size = 5
        // Assert every id not null
        // Assert every userId > 0
        given()
                .queryParam("_limit", 5)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("$", hasSize(5))
                .body("id", everyItem(notNullValue()))
                .body("userId", everyItem(greaterThan(0)));
    }

    @Test
    void getPosts_whenFilteredByUserId_returnsOnlyMatchingResults() {
        // GET /posts?userId=1
        // Assert 200
        // Assert response not empty
        // Assert every userId = 1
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
    void getPosts_whenFilteredAndLimited_validatesCombinedConstraints() {
        // GET /posts?userId=1&_limit=5
        // Assert 200
        // Assert size = 5
        // Assert every userId = 1
        // Assert every id not null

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

    @Test
    void getCommentsForPost_whenPostExists_validatesEmailsAndPostId() {
        // GET /posts/1/comments
        // Assert 200
        // Assert response not empty
        // Assert every postId = 1
        // Assert every email contains "@"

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
    void getPosts_whenLimitedToFour_validatesIdsAreUnique() {
        // GET /posts?_limit=4
        // Assert 200
        // Assert size = 4
        // Extract ids
        // Assert ids are unique (Java assertion)

        List<Integer> ids = given()
                .queryParam("_limit", 4)
                .when()
                .get("/posts")
                .then()
                .body("$", hasSize(4))
                .extract().path("id");

        assertEquals((ids).size(), new HashSet<>(ids));

    }

    @Test
    void getPosts_whenFilteredByInvalidUserId_returnsEmptyList() {
        // GET /posts?userId=9999
        // Assert 200
        // Assert response is empty
        given()
                .queryParam("userId", 999999)
                .when()
                .get("/posts")
                .then()
                .statusCode(200)
                .body("$", empty());
    }

    @Test
    void getPosts_whenLimitedToTwo_deserializesAndValidatesInJava() {
        // GET /posts?_limit=2
        // Deserialize into PostResponse[]
        // Assert length = 2
        // Assert both ids > 0

        PostResponse[] response =
                given()
                        .queryParam("_limit", 2)
                        .when()
                        .get("/posts")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(PostResponse[].class);

        assertEquals(2, response.length);
        assertTrue(response[0].getId() > 0);
        assertTrue(response[1].getId() > 0);
    }

    @Test
    void getPostById_whenCalled_validatesJsonContentTypeHeader() {
        // GET /posts/1
        // Assert 200
        // Assert Content-Type contains "application/json"

        given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .header("Content-Type", containsString("application/json"));
    }

    void endToEnd_whenCallingPostsAndComments_validatesHeadersCollectionsAndDeserialization() {
//    Write one JUnit test that calls GET /posts with query param _limit=5, and in the same test you must include all of these checks:
//    Assert HTTP 200
//    Assert header Content-Type contains "application/json"
//    Assert the response is an array
//    Assert the array is not empty
//    Assert the array has size = 5
//    Assert every item has:
//    id not null
//    userId > 0
//    title not empty
//    Extract the response into PostResponse[] and assert in Java:
//    array length = 5
//    first two items’ id values are different
//    Extract all id values and assert in Java:
//    all ids are unique (no duplicates)

        PostResponse[] responses =
                given()
                        .queryParam("_limit", 5)
                        .when()
                        .get("/posts")
                        .then()
                        .statusCode(200)
                        .header("Content-Type", containsString("application/json"))
                        .body("$", not(empty()))
                        .body("$", hasSize(5))
                        .body("id", everyItem(notNullValue()))
                        .body("userId", everyItem(greaterThan(0)))
                        .body("title", everyItem(not(isEmptyOrNullString())))
                        .extract()
                        .as(PostResponse[].class);

        assertEquals(5, responses.length);

        int firstId = responses[0].getId();
        int secondId = responses[1].getId();
        assertNotEquals(firstId, secondId);

        List<Integer> ids = Arrays.stream(responses).map(PostResponse::getId).toList();
        assertEquals(ids.size(), new HashSet<>(ids).size());
        assertTrue(responses.length > 0);

    }
}
