package za.co.gabos.web.controllers;

import io.javalin.http.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.gabos.user.User;

import java.util.Map;

import static org.mockito.Mockito.*;

class ExpensesControllerTest {

    private Context ctx;
    private ExpensesController controller;

    @BeforeEach
    void setUp() {
        ctx = mock(Context.class);
        controller = new ExpensesController();
    }

    @Test
    void viewWhenUserNotLoggedInRedirectsToLogin() {
        when(ctx.sessionAttribute("user")).thenReturn(null);

        controller.view(ctx);

        verify(ctx).redirect("/login");
        verify(ctx, never()).render(anyString(), any());
    }

    @Test
    void viewWhenUserLoggedInRendersExpensePage() {
        User fakeUser = new User(1, "david@example.com", "secret123");
        when(ctx.sessionAttribute("user")).thenReturn(fakeUser);

        controller.view(ctx);

        verify(ctx).render("expense.html", Map.of("email", "david@example.com"));
        verify(ctx, never()).redirect(anyString());
    }
}