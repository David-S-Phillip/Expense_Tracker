package za.co.gabos;

import io.javalin.Javalin;
import io.javalin.rendering.template.JavalinThymeleaf;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import za.co.gabos.persistance.Database;
import za.co.gabos.web.routes.Routes;

/**
 * This is the runner class we use this class to start up the server
 * start the thymeleaf engine
 * we tell it where the HTML files are located 'resolver.setPrefix' --> tells thymeleaf to look inside src/main/resources/ folder
 * After creating the paths we hand it to the thymeleaf engine
 * If we run the docker image inside the container, the database starts fresh, why because a docker container file system is ephemeral --> it clears ones the container closes
 * We can however link it by creating a volume and using the make file to link a database to the container, that way when we persist data while running inside the docker container that data will be saved on the laptop and visa versa for retrieving information.
 * Had to implement a environment variable for PORT, bc when deploying the cloud gives us a random port number
 * Environment variables are key=value pairs, so on the servers os theres a key called PORT and the value is 5000 e.g so it will feet it into our PORT
 */
public class App {
    private final Javalin server;
//    private final Database db = new Database("jdbc:sqlite:expense_tracker.db");
    private final Database db = new Database("jdbc:sqlite:data/expense_tracker.db");
    private static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "5050"));

    /**
     * Starts the Thymeleaf engine
     * ClassLoaderTemplateResolver --> this knows that our HTML files are inside src/main/resources the class path
     * 'resolver.setPrefix' attaches the location of a subfolder inside src/main/resources
     * After that we create the engine and hand it the location of the HTML files
     * We reference the attribute of javalin and tell it all the static files in this case our css file is located in the src/main/resources/public folder
     * we give javalin the Thymeleaf engine
     * We hand our routes, basically the responses to HTTP request and what controller and methods in that controller will be called
     * P.S bruv this is the constructor DUM DUM DUM!!!
     */
    public App() {
        db.initializeDatabase();
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");

        TemplateEngine templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        this.server = Javalin.create(config -> {
            config.staticFiles.add("/public");
            config.fileRenderer(new JavalinThymeleaf(templateEngine));
        });

        Routes.configure(this.server, db);
    }

    public void start(int port) {
        this.server.start(port);
    }

    public void stop() {
        this.server.stop();
    }

    public static void main(String[] args) {
        new App().start(PORT);
    }
}