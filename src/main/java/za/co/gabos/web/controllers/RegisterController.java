package za.co.gabos.web.controllers;

import io.javalin.http.Context;
import za.co.gabos.persistance.userPersistance.UserDAO;
import za.co.gabos.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static za.co.gabos.security.PasswordHasher.hash;

/**
 * This is responsible for handeling requests from the Register.html class
 * when the user clicks the Register button
 * We first check if the fields are empty or null
 * Then we check if the users email is already registered
 * We need a instance if userDAO --> bc we use methods to check the users table in the database
 * Context || ctx --> this is what represents the whole HTTP REQUEST
 */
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
//        if (name == null || name.isEmpty() || surname == null || surname.isEmpty() || email == null || email.isBlank() || password == null || password.isBlank()) {
//            ctx.render("register.html", Map.of("error", "Email and password are required"));
//            return;
//        }
        // this hashmap is to collect all our errors for fields in the registration form, if one of those are empty we can tell the user which specific field needs to be filled
        Map<String, String> errors = new HashMap<>();

        System.out.println("name=" + name + ", surname=" + surname + ", email=" + email + ", errors=" + errors);
        if (name == null || name.isBlank()){
            errors.put("name", "Name is required");
        }

        if (surname == null || surname.isBlank()){
            errors.put("surname", "Surname is required");
        }

        if (email == null || email.isBlank()){
            errors.put("email", "Email is required");
        }

        if (password == null || password.isBlank()){
            errors.put("password", "Password is required");
        }

        // adding a hashmap here so that if a user has data in fields but are missing, those fields wont loose the information
        if (!errors.isEmpty()){
            Map<String, Object> model = new HashMap<>();
            model.put("errors", errors);
            model.put("name", name);
            model.put("surname", surname);
            model.put("email", email);
            ctx.render("register.html", model);
            return;
        }


        Optional<User> existingUser = userDAO.findByEmail(email);
        if (existingUser.isPresent()) {
            ctx.render("register.html", Map.of("error", "Email already registered"));
            return;
        }

        String hashedPassword = hash(password);
        User newUser = new User(name, surname, email, hashedPassword);
        userDAO.createUser(newUser);

        ctx.redirect("/login");
    }
}