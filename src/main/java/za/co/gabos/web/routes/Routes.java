package za.co.gabos.web.routes;

import io.javalin.Javalin;
import za.co.gabos.persistance.Database;
import za.co.gabos.persistance.categoryPersistance.CategoryDAO;
import za.co.gabos.persistance.categoryPersistance.CategoryDAODb;
import za.co.gabos.persistance.expensePersistance.ExpenseDAO;
import za.co.gabos.persistance.expensePersistance.ExpenseDAODb;
import za.co.gabos.persistance.userPersistance.UserDAO;
import za.co.gabos.persistance.userPersistance.UserDAODb;
import za.co.gabos.web.controllers.ExpensesController;
import za.co.gabos.web.controllers.LoginController;
import za.co.gabos.web.controllers.RegisterController;

public class Routes {
    public static final String LOGIN_PAGE = "/login";
    public static final String EXPENSES_PAGE = "/expense";
    public static final String REGISTRATION_PAGE = "/register";
    public static final String ADD_EXPENSE_PAGE = "/expense/add";
    public static final String DELETE_EXPENSE = "/expense/{id}/delete";
    public static final String LOGOUT_PAGE = "/logout";


    public static void configure(Javalin app, Database db){
        UserDAO userDao = new UserDAODb(db);
        ExpenseDAO expenseDao = new ExpenseDAODb(db);
        CategoryDAO categoryDao = new CategoryDAODb(db);

        LoginController loginController = new LoginController(userDao);
        ExpensesController expensesController = new ExpensesController(expenseDao, categoryDao);
        RegisterController registerController = new RegisterController(userDao);

        app.get("/", ctx -> ctx.redirect(LOGIN_PAGE));
        app.get(LOGIN_PAGE, loginController::view);
        app.post(LOGIN_PAGE, loginController::login);

//        app.get(EXPENSES_PAGE, expensesController::view);
        app.get(REGISTRATION_PAGE, registerController::view);
        app.post(REGISTRATION_PAGE, registerController::register);

        app.get(EXPENSES_PAGE, expensesController::view);
        app.get(ADD_EXPENSE_PAGE, expensesController::showAddForm);
        app.post(EXPENSES_PAGE, expensesController::create);
        app.post(DELETE_EXPENSE, expensesController::delete);

        app.post(LOGOUT_PAGE, loginController::logout);
    }

    // 1. Existing callers (like old tests or App.java) still work untouched:
    public static void configure(Javalin app) {
        configure(app, new Database("jdbc:sqlite:expense_tracker.db"));
    }

//    public static void configure(Javalin app) {
//        app.get("/", ctx -> ctx.redirect(LOGIN_PAGE));
//        app.get(LOGIN_PAGE, loginController.view());
//        app.post(LOGIN_PAGE, loginController.login());
//    }
}
