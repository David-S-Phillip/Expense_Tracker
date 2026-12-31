package za.co.gabos.web.controllers;

import io.javalin.http.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.gabos.persistance.userPersistance.UserDAO;
import za.co.gabos.user.User;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterControllerTest {

    private UserDAO userDAO;
    private Context ctx;
    private RegisterController controller;

    @BeforeEach
    void setUp() {
        userDAO = mock(UserDAO.class);
        ctx = mock(Context.class);
        controller = new RegisterController(userDAO);
    }

    @Test
    void viewRendersRegisterPage() {
        controller.view(ctx);
        verify(ctx).render("register.html");
    }

    /**
     * Tests if we leave the email part empty or just filled with spaces
     * The response from the server should be an error
     * Will introduce proper error handling later stage
     * had to change it, bc error handling changed in the register.html form
     */
    @Test
    void registerWithBlankFieldsShowsError() {
        when(ctx.formParam("name")).thenReturn(null);
        when(ctx.formParam("surname")).thenReturn("     ");
        when(ctx.formParam("email")).thenReturn("   ");
        when(ctx.formParam("password")).thenReturn("secret");

        controller.register(ctx);

        Map<String, String> expectedErrors = Map.of(
                "name", "Name is required",
                "surname", "Surname is required",
                "email", "Email is required");

        verify(ctx).render(eq("register.html"),
                argThat(model -> expectedErrors.equals(model.get("errors"))));
        verify(userDAO, never()).createUser(any(User.class));
    }

    /**
     * Cannot register a new account with a existing account on the database
     * The DAO class returns the instance of the user using the email address to find it.
     * Resulting in a error Email already registered message
     */
    @Test
    void registerWithExistingEmailShowsError() {
        when(ctx.formParam("name")).thenReturn("userExistsName");
        when(ctx.formParam("surname")).thenReturn("userExistsSurname");
        when(ctx.formParam("email")).thenReturn("david@test.com");
        when(ctx.formParam("password")).thenReturn("secret");
        when(userDAO.findByEmail("david@test.com"))
                .thenReturn(Optional.of(new User("userExistsName", "userExistsSurname", "david@test.com", "oldpass")));

        controller.register(ctx);

        verify(ctx).render("register.html", Map.of("error", "Email already registered"));
        verify(userDAO, never()).createUser(any(User.class));
    }

    /**
     * Happy path
     * Creates a account and saves it to the Database
     * redirects user to the login screen so they can login
     */
    @Test
    void registerWithValidNewUserSavesAndRedirects() {
        when(ctx.formParam("name")).thenReturn("userName");
        when(ctx.formParam("surname")).thenReturn("userSurname");
        when(ctx.formParam("email")).thenReturn("new@test.com");
        when(ctx.formParam("password")).thenReturn("secret");
        when(userDAO.findByEmail("new@test.com")).thenReturn(Optional.empty());

        controller.register(ctx);

        verify(userDAO).createUser(any(User.class));
        verify(ctx).redirect("/login");
    }
}