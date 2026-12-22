package za.co.gabos.web.controllers;

import io.javalin.http.Context;
import za.co.gabos.category.Category;
import za.co.gabos.expense.Expense;
import za.co.gabos.persistance.categoryPersistance.CategoryDAO;
import za.co.gabos.persistance.expensePersistance.ExpenseDAO;
import za.co.gabos.user.User;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * This is the Expenses Controller responsible for handeling the GET. POST Requests and redirecting the user to specific webpages
 */
public class ExpensesController {

    private final ExpenseDAO expenseDAO;
    private final CategoryDAO categoryDAO;

    public ExpensesController(ExpenseDAO expenseDAO, CategoryDAO categoryDAO){
        this.expenseDAO = expenseDAO;
        this.categoryDAO = categoryDAO;
    }

    /**
     * View has changes, we first check if the user is logged in, sessionAttritbute access the session key stored inside the cookie jar xoxo
     * We save all Expenses inside a list from the database, how because findByUserId returns a Expense object
     * inside the thymeleaf template expenses is saved in a $expenses variable, so it will iterate through the list displaying all expenses for the logged in user
     * @param ctx
     */
    public void view(Context ctx) {
        User currentUser = ctx.sessionAttribute("user");

        if (currentUser == null) {
            ctx.redirect("/login");
            return;
        }

        List<Expense> expenses = expenseDAO.findByUserId(currentUser.getId());
        List<Category> categories = categoryDAO.findAll();


        Map<Integer, String> categoryNames = new HashMap<>();
        for (Category category : categories) {
            categoryNames.put(category.getId(), category.getName());
        }

        ctx.render("expense.html", Map.of(
                "email", currentUser.getEmail(),
                "expenses", expenses,
                "categoryNames", categoryNames
        ));

    }

    /**
     * Once clicking the hyperlink add expense we redirect to add-expense.html but im not sure how we capture the hyperlink
     * my guess in the routes when we use GET /endpoint we call this method
     * @param ctx
     */
    public void showAddForm(Context ctx) {
        User currentUser = ctx.sessionAttribute("user");

        if (currentUser == null) {
            ctx.redirect("/login");
            return;
        }

        List<Category> categories = categoryDAO.findAll();
        ctx.render("add-expense.html", Map.of("categories", categories));
    }

    /**
     * This is used to create a expense of add-expense.html
     * we capture all the information from the box fields using formParam bc standard HTML form submits data in a POST request in form-encoded text
     * We use that information stored in variables to create a Expense object
     * Then we persist it to the logged in users expenses table
     * @param ctx
     */
    public void create(Context ctx) {
        User currentUser = ctx.sessionAttribute("user");

        if (currentUser == null) {
            ctx.redirect("/login");
            return;
        }

        String description = ctx.formParam("description");
        double amount = Double.parseDouble(ctx.formParam("amount"));
        int categoryId = Integer.parseInt(ctx.formParam("category_id"));
        LocalDate date = LocalDate.parse(ctx.formParam("expense_date"));

        Expense expense = new Expense(currentUser.getId(), categoryId, description, amount, date);
        expenseDAO.create(expense);

        ctx.redirect("/expense");
    }

    /**
     * Simple Delete a expense entry by clicking the delete button
     * We first check if the expense displayed on the website exists in the database you know how these ai agents are breaking everything # skynet is comming
     * We also verify if the user requesting to delete a entry is linked to the table via a foreign key. Basically does the expense belong to the logged in user.
     * @param ctx
     */
    public void delete(Context ctx) {
        User currentUser = ctx.sessionAttribute("user");

        if (currentUser == null) {
            ctx.redirect("/login");
            return;
        }

        int expenseId = Integer.parseInt(ctx.pathParam("id"));
        Optional<Expense> existing = expenseDAO.findById(expenseId);
        if (existing.isPresent() && existing.get().getUserId() == currentUser.getId()) {
            expenseDAO.deleteById(expenseId);
        }

        ctx.redirect("/expense");
    }



}
