package za.co.gabos.web.controllers;

import org.junit.jupiter.api.BeforeEach;
import za.co.gabos.persistance.userPersistance.UserDAO;
import io.javalin.http.Context;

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

    }

}
