package prep.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API-тесты на Rest Assured против публичного тестового стенда
 * https://jsonplaceholder.typicode.com (бесплатный fake REST API).
 *
 * Что демонстрируем (всё это спрашивают на собесе):
 *  - given/when/then стиль;
 *  - переиспользуемый RequestSpecification (base URI, content-type, логирование);
 *  - проверка HTTP-статусов, заголовков, тела (Hamcrest-матчеры);
 *  - path/query параметры;
 *  - POST с телом и проверка ответа;
 *  - негативный сценарий: 404;
 *  - контрактная проверка: структура объекта и типы полей;
 *  - извлечение значения из ответа (extract) и передача в следующий запрос.
 */
class JsonPlaceholderApiTest {

    private static RequestSpecification spec;

    @BeforeAll
    static void setUp() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);
        spec = new RequestSpecBuilder()
                .setBaseUri("https://jsonplaceholder.typicode.com")
                .setContentType(ContentType.JSON)
                .build();
    }

    @Test
    @DisplayName("GET /posts/1: статус 200, заголовок JSON, контракт полей")
    void getPostById() {
        given().spec(spec)
                .when().get("/posts/1")
                .then()
                .statusCode(200)
                .contentType(containsString("application/json"))
                // контракт: обязательные поля и их типы/ограничения
                .body("id", equalTo(1))
                .body("userId", notNullValue())
                .body("title", not(emptyString()))
                .body("body", notNullValue());
    }

    @Test
    @DisplayName("GET /posts: коллекция не пустая, все элементы соответствуют контракту")
    void getAllPosts() {
        given().spec(spec)
                .when().get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("id", everyItem(notNullValue()))
                .body("title", everyItem(not(emptyString())));
    }

    @Test
    @DisplayName("Query-параметры: фильтрация /posts?userId=1")
    void getPostsFilteredByQueryParam() {
        given().spec(spec)
                .queryParam("userId", 1)
                .when().get("/posts")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("userId", everyItem(equalTo(1)));
    }

    @Test
    @DisplayName("POST /posts: создание ресурса, проверка эха полей и нового id")
    void createPost() {
        Map<String, Object> newPost = Map.of(
                "title", "qa interview prep",
                "body", "post created by rest assured test",
                "userId", 1
        );

        given().spec(spec)
                .body(newPost)
                .when().post("/posts")
                .then()
                .statusCode(201) // 201 Created, не 200 — частый вопрос про семантику статусов
                .body("id", notNullValue())
                .body("title", equalTo("qa interview prep"))
                .body("userId", equalTo(1));
    }

    @Test
    @DisplayName("Негатив: GET несуществующего ресурса -> 404")
    void getNonExistentPost() {
        given().spec(spec)
                .when().get("/posts/999999")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Цепочка: extract userId из поста -> запрос пользователя -> сверка")
    void chainedRequestsWithExtract() {
        // 1. берём пост и извлекаем userId
        Integer userId = given().spec(spec)
                .when().get("/posts/1")
                .then().statusCode(200)
                .extract().path("userId");

        // 2. запрашиваем этого пользователя и проверяем, что id совпал
        given().spec(spec)
                .pathParam("id", userId)
                .when().get("/users/{id}")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("email", containsString("@"))
                .body("address.city", notNullValue()); // вложенный объект — dot-notation в GPath
    }

    @Test
    @DisplayName("Время ответа: sanity-лимит (не перф-тест, а сторож от деградации)")
    void responseTimeSanity() {
        given().spec(spec)
                .when().get("/posts/1")
                .then()
                .statusCode(200)
                .time(lessThan(10_000L)); // мс
    }
}
