package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

@DisplayName("Авторизация пользователя")
public class UserLoginTest {
    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
        Response createResponse = userClient.createUser(user);
        assertEquals(200, createResponse.statusCode());
        accessToken = createResponse.jsonPath().getString("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин существующего пользователя")
    @Description("Успешный вход в систему")
    public void loginExistingUserShouldBeSuccess() {
        Response response = userClient.loginUser(user);
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("accessToken"));
    }

    @Test
    @DisplayName("Логин с неверным email")
    @Description("Неверный адрес электронной почты")
    public void loginWithWrongEmailShouldReturn401() {
        User wrongUser = new User("wrong@test.ru", user.getPassword(), user.getName());
        Response response = userClient.loginUser(wrongUser);
        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Неверный пароль")
    public void loginWithWrongPasswordShouldReturn401() {
        User wrongUser = new User(user.getEmail(), "wrongPass", user.getName());
        Response response = userClient.loginUser(wrongUser);
        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Логин без email")
    @Description("Поле email отсутствует в запросе")
    public void loginWithoutEmailShouldReturn401() {
        user.setEmail(null);
        Response response = userClient.loginUser(user);
        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
    }
}