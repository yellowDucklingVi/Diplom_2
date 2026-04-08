package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

@DisplayName("Создание заказа")
public class OrderCreateTest {
    private UserClient userClient;
    private OrderClient orderClient;
    private User user;
    private String accessToken;
    private String validIngredientHash;

    private static final String FALLBACK_INGREDIENT_HASH = "60d3b41abdacab0026a733c6";

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();
        user = UserGenerator.getRandomUser();

        Response createResponse = userClient.createUser(user);
        assertEquals(200, createResponse.statusCode());
        accessToken = createResponse.jsonPath().getString("accessToken");

        Response ingredientsResponse = orderClient.getIngredients();
        if (ingredientsResponse.statusCode() == 200) {
            String hash = ingredientsResponse.jsonPath().getString("data[0]._id");
            validIngredientHash = (hash != null && !hash.isEmpty()) ? hash : FALLBACK_INGREDIENT_HASH;
        } else {
            validIngredientHash = FALLBACK_INGREDIENT_HASH;
        }
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("Авторизованный пользователь передаёт валидные ингредиенты")
    public void createOrderWithAuthAndIngredientsShouldBeSuccess() {
        Order order = new Order(Collections.singletonList(validIngredientHash));
        Response response = orderClient.createOrder(order, accessToken);
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getInt("order.number"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Запрос без токена авторизации")
    public void createOrderWithoutAuthShouldReturn401() {
        Order order = new Order(Collections.singletonList(validIngredientHash));
        Response response = orderClient.createOrderWithoutAuth(order);
        assertEquals(401, response.statusCode());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Пустой список ингредиентов")
    public void createOrderWithoutIngredientsShouldReturn400() {
        Order order = new Order(Collections.emptyList());
        Response response = orderClient.createOrder(order, accessToken);
        assertEquals(400, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Ingredient ids must be provided", response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Создание заказа с невалидным хешем ингредиента")
    @Description("Передан несуществующий идентификатор ингредиента")
    public void createOrderWithInvalidIngredientHashShouldReturn500() {
        Order order = new Order(Collections.singletonList("invalid_hash"));
        Response response = orderClient.createOrder(order, accessToken);
        assertEquals(500, response.statusCode());
    }

    @Test
    @DisplayName("Создание заказа с несколькими ингредиентами")
    @Description("Передано несколько ингредиентов")
    public void createOrderWithMultipleIngredientsShouldBeSuccess() {
        Order order = new Order(Arrays.asList(validIngredientHash, validIngredientHash));
        Response response = orderClient.createOrder(order, accessToken);
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getInt("order.number"));
    }
}