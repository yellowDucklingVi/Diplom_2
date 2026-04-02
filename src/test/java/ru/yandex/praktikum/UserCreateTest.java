package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

@DisplayName("Создание пользователя")
public class UserCreateTest {
    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешной регистрации нового пользователя")
    public void createUniqueUserShouldBeSuccess() {
        Response response = userClient.createUser(user);
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("accessToken"));
        accessToken = response.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание уже существующего пользователя")
    @Description("Попытка повторной регистрации того же пользователя")
    public void createExistingUserShouldReturn403() {
        Response firstResponse = userClient.createUser(user);
        assertEquals(200, firstResponse.statusCode());
        accessToken = firstResponse.jsonPath().getString("accessToken");

        Response secondResponse = userClient.createUser(user);
        assertEquals(403, secondResponse.statusCode());
        assertFalse(secondResponse.jsonPath().getBoolean("success"));
        assertEquals("User already exists", secondResponse.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Поле email не передано")
    public void createUserWithoutEmailShouldReturn403() {
        user.setEmail(null);
        Response response = userClient.createUser(user);
        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields", response.jsonPath().getString("message"));
        accessToken = null;
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    @Description("Поле password не передано")
    public void createUserWithoutPasswordShouldReturn403() {
        user.setPassword(null);
        Response response = userClient.createUser(user);
        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields", response.jsonPath().getString("message"));
        accessToken = null;
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    @Description("Поле name не передано")
    public void createUserWithoutNameShouldReturn403() {
        user.setName(null);
        Response response = userClient.createUser(user);
        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields", response.jsonPath().getString("message"));
        accessToken = null;
    }
}