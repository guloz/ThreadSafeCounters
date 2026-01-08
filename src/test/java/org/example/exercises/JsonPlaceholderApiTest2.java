package org.example.exercises;

import org.example.base.BaseApiTest;
import org.example.model.PostRequest;
import org.example.model.PostResponse;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class JsonPlaceholderApiTest2 extends BaseApiTest {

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
    void shouldReturn404ForUnknownPost() {
        given()
                .when()
                .get("/posts/999999")
                .then()
                .statusCode(404);
    }

    @Test
    void shouldCreatePost_usingPojoBody() {
        PostRequest request = new PostRequest("hello", "world", 1);

        given()
                .contentType("application/json")
                .body(request) // POJO -> JSON
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .header("Content-Type", containsString("application/json"))
                .body("id", notNullValue())
                .body("title", equalTo("hello"))
                .body("body", equalTo("world"))
                .body("userId", equalTo(1));
    }

    @Test
    void shouldCreatePost_usingRawJsonBody() {
        String json = """
                {
                  "title": "hello",
                  "body": "world",
                  "userId": 1
                }
                """;

        given()
                .contentType("application/json")
                .body(json) // raw JSON
                .when()
                .post("/posts")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("hello"));
    }

    @Test
    void shouldDeserializeResponseIntoPojo() {
        PostResponse response =
                given()
                        .when()
                        .get("/posts/1")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(PostResponse.class);

        assertEquals(1, response.getId());
        assertNotNull(response.getTitle());
        assertTrue(response.getTitle().length() > 0);
    }
}
