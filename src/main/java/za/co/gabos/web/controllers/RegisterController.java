package za.co.gabos.web.controllers;

import io.javalin.http.Context;
import za.co.gabos.persistance.userPersistance.UserDAO;
import za.co.gabos.user.User;

import java.util.Map;
import java.util.Optional;

public class RegisterController {

    private final UserDAO userDAO;

    public RegisterController(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public void view(Context ctx) {
        ctx.render("register.html");
    }

    public void register(Context ctx) {
        String name = ctx.formParam("name");
        String surname = ctx.formParam("surname");
        String email = ctx.formParam("email");
        String password = ctx.formParam("password");
        // is there a way for us to tell the user e.g thymeleaf what field is empty or null instead of generic sentence
        if (name == null || name.isEmpty() || surname == null || surname.isEmpty() || email == null || email.isBlank() || password == null || password.isBlank()) {
            ctx.render("register.html", Map.of("error", "Email and password are required"));
            return;
        }

        Optional<User> existingUser = userDAO.findByEmail(email);
        if (existingUser.isPresent()) {
            ctx.render("register.html", Map.of("error", "Email already registered"));
            return;
        }

        User newUser = new User(name, surname, email, password);
        userDAO.createUser(newUser);

        ctx.redirect("/login");
    }
}