package za.co.gabos.web.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.gabos.persistance.userPersistance.UserDAO;
import io.javalin.http.Context;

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



}
