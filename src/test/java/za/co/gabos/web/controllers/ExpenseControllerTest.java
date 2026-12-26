package za.co.gabos.web.controllers;

import io.javalin.http.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.gabos.persistance.categoryPersistance.CategoryDAO;
import za.co.gabos.persistance.expensePersistance.ExpenseDAO;
import za.co.gabos.user.User;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

class ExpenseControllerTest {

    private Context ctx;
    private ExpensesController controller;
    private CategoryDAO categoryDao;
    private ExpenseDAO expenseDao;

    @BeforeEach
    void setUp() {
        ctx = mock(Context.class);
        expenseDao = mock(ExpenseDAO.class);
        categoryDao = mock(CategoryDAO.class);
        controller = new ExpensesController(expenseDao, categoryDao);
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
        User fakeUser = new User(1,"david","ferb", "david@example.com", "secret123");
        when(ctx.sessionAttribute("user")).thenReturn(fakeUser);
        when(expenseDao.findByUserId(1)).thenReturn(List.of());
        when(categoryDao.findAll()).thenReturn(List.of());

        controller.view(ctx);

        verify(ctx).render(eq("expense.html"), anyMap());
        verify(ctx, never()).redirect(anyString());
    }
}