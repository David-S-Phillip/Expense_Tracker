package za.co.gabos.web.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.gabos.persistance.userPersistance.UserDAO;
import io.javalin.http.Context;
import za.co.gabos.user.User;

import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * This tests the loginController class
 * The logic if a user types in a user that does not exist or a user that does exist with the wrong password
 */
public class LoginControllerTest {

    private UserDAO userDAO;
    private Context ctx;
    private LoginController controller;

    @BeforeEach
    void setUp(){
        userDAO = mock(UserDAO.class);
        ctx = mock(Context.class);
        controller = new LoginController(userDAO);

    }

    /**
     * Tests if we input a user that does not exist, the controller checks the database returns a empty <optional>
     * Using mockito we tell it what to do
     */
    @Test
    void loginWhenUserNotFound(){
        when(ctx.formParam("email")).thenReturn("ghost@example.com");
        when(ctx.formParam("password")).thenReturn("secret123");
        when(userDAO.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        controller.login(ctx);

        verify(ctx).render("login.html", Map.of("error","User not found"));
        verify(ctx,never()).redirect(anyString());
    }

    /**
     * Test if the username exist in the databse but the password does not match, will tell the user its either a username or password error
     */
    @Test
    void login_whenPasswordIsWrong() {
        User fakeUser = new User(1,"david","ferb", "david@example.com", "correctPassword");
        when(ctx.formParam("email")).thenReturn("david@example.com");
        when(ctx.formParam("password")).thenReturn("wrongPassword");
        when(userDAO.findByEmail("david@example.com")).thenReturn(Optional.of(fakeUser));

        controller.login(ctx);

        verify(ctx).render("login.html", Map.of("error", "password or user not found"));
        verify(ctx, never()).sessionAttribute(anyString(), any());
        verify(ctx, never()).redirect(anyString());
    }

    /**
     * The happy path test, user exists and password is correct
     */
    @Test
    void login_whenCredentialsMatch_savesUserToSessionAndRedirects() {
        // Arrange
        User fakeUser = new User(1,"userName","userSurname", "david@example.com", "correctPassword");
        when(ctx.formParam("email")).thenReturn("david@example.com");
        when(ctx.formParam("password")).thenReturn("correctPassword");
        when(userDAO.findByEmail("david@example.com")).thenReturn(Optional.of(fakeUser));

        controller.login(ctx);

        verify(ctx).sessionAttribute("user", fakeUser);
        verify(ctx).redirect("/expense");
    }

}
