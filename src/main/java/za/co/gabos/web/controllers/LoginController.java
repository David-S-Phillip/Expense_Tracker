package za.co.gabos.web.controllers;
import io.javalin.http.Handler;
import za.co.gabos.persistance.userPersistance.UserDAO;
import za.co.gabos.persistance.userPersistance.UserDAODb;
import io.javalin.http.Context;
import za.co.gabos.security.PasswordHasher;
import za.co.gabos.user.User;

import java.util.Map;
import java.util.Optional;

/**
 * Login controller
 * responsible for handling the login button after credentials have been confirmed
 * We need access to the user database so we can use methods to search for potential user logins
 *
 */
public class LoginController {
    private final UserDAO userDAO;

    public LoginController(UserDAO userDAO){
        this.userDAO = userDAO;
    }

    /**
     * The most important lol
     * Just our login screen that takes a users email and password
     * @param ctx
     */
    public void view(Context ctx) {
        ctx.render("login.html", Map.of());
    }

    /**
     * What we use to validate a users credentials
     * Since after clicking the login button the browser sends a POST request and inside the request body is the email and password, but because its content type is that of application
     * We use formParam to retrieve the information.
     * "email" is the key in the HTML page --> the varaible
     * Will implement better validation and precise error handeling in later version
     * @param ctx
     */
    public void login(Context ctx){
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");
        Optional<User> user = userDAO.findByEmail(email);

        if (user.isEmpty()){
            ctx.render("login.html", Map.of("error", "User not found"));
            return;
        }

        if (user.isPresent() && PasswordHasher.verification(password, user.get().getPassword())) {
            ctx.sessionAttribute("user", user.get());
            ctx.redirect("/expense");
        } else{
            ctx.render("login.html", Map.of("error", "password or user not found"));
        }
    }

    /**
     * Ends the session and redirects back to the login page
     * @param ctx
     */
    public void logout(Context ctx){
        ctx.req().getSession().invalidate();
        ctx.redirect("/login");
    }




}
