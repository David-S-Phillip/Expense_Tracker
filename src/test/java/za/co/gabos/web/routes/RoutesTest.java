package za.co.gabos.web.routes;

import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import za.co.gabos.persistance.Database;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Using Integration testing, we spin up a server, use a database in memory,
 * and ensure we get the correct responses from the controller methods.
 * Gemini came through here
 */
class RoutesTest {

    /**
     * Helper method that copies what the App() method does in main
     * Basically start the Thymeleaf engine
     * Give it the location of the HTML files
     * Hand the configure Thymeleaf engine to Javalin
     * Tell Javalin where any static files are such as our css file
     * And finally configure the server by telling it what class to use for Routes and the database
     * @return
     */
    private Javalin createTestApp() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(templateEngine));
        });

        Database inMemoryDb = new Database("jdbc:sqlite::memory:");
        Routes.configure(app, inMemoryDb);
        return app;
    }

    /**
     * Testing if i click 'http://localhost:5050/' it redirects to the endpoint /login just remember this spins up on a random port
     * Response code is 200 OK
     * LOGIN PAGE is loaded
     */
    @Test
    void rootRedirectsToLogin() {
        JavalinTest.test(createTestApp(), (server, client) -> {
            Response response = client.get("/");
            assertEquals(200, response.code());
            assertEquals(Routes.LOGIN_PAGE, response.request().url().encodedPath());
        });
    }



    @Test
    void loginPageIsReachable() {
        JavalinTest.test(createTestApp(), (server, client) -> {
            Response response = client.get(Routes.LOGIN_PAGE);
            assertEquals(200, response.code());
        });
    }

    @Test
    void registerPageIsReachable() {
        JavalinTest.test(createTestApp(), (server, client) -> {
            Response response = client.get(Routes.REGISTRATION_PAGE);
            assertEquals(200, response.code());
        });
    }
}