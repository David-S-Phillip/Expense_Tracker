# Expense Tracker

Welcome, fellow struggling individual—it is I, yourself. Since we are in the Matrix and due to ongoing strikes and looting the red and blue pills are out of stock, don't fear: we have another choice... **called Reality.**

This project was meant to track my spending habits, but as life goes, self-control is much more difficult to master than tracking expenses.

I built this to understand API endpoints, how HTTP requests work, and the difference between sending data in a `GET` request versus a `POST` request. What started as something simple quickly made me realise that even a "basic" login screen takes a lot of work to get right.
Make use of MVC pattern, understanding server side generation with the help of thymeleaf and the DAO Pattern, server-side rendering.

> **Security Note (V1):** In V1, data is persisted in plain text so anyone inspecting the database can see your username and password. **Please do not use your real credentials!** Password hashing is planned for V1.1.


> **Security Note (V1.1):** Implemented the jBCrypt library that handles hashing passwords and persisting it into the database  **Please do not use your real credentials!** Password hashing has been achieved, but due to recent events even my little program might be at risk and i don't have insurance.

## Tech Stack
* **Language:** Java
* **Web Framework:** Javalin
* **Templating (SSR):** Thymeleaf
* **Database:** SQLite (JDBC)
* **Build Tool:** Maven
* **Testing:** JUnit 5 & JavalinTest
* **jBCrypt** Hashing + SALT



## File Structure
```
.
└── src/
├── main/
│   ├── java
│   ├── resources/
│   │   ├── public/
│   │   │   └── css/
│   │   │       └── style.css
│   │   ├── templates/
│   │   │   ├── add-expense.html
│   │   │   ├── expense.html
│   │   │   ├── login.html
│   │   │   └── register.html
│   │   └── schema.sql
│   └── za/
│       └── co/
│           ├── gabos/
│           │   ├── category/
│           │   │   └── Category.java
│           │   ├── expense/
│           │   │   └── Expense.java
│           │   ├── persistance/
│           │   │   ├── categoryPersistance/
│           │   │   │   ├── CategoryDAO.java --> Interface
│           │   │   │   └── CategoryDAODb.java
│           │   │   ├── expensePersistance/
│           │   │   │   ├── ExpenseDAO.java --> Interface
│           │   │   │   └── ExpenseDAODb.java
│           │   │   ├── userPersistance/
│           │   │   │   ├── UserDAO.java --> Interface
│           │   │   │   └── UserDAODb.java
│           │   │   └── Database.java --> Creates the JDBC connection, initialises the schema.sql
│           │   ├── user/
│           │   │   └── User.java
│           │   └── web/
│           │       ├── controllers --> Responsible for creating responses for HTML REQUESTS, in this Porject only POST and GET requests/
│           │       │   ├── ExpensesController.java
│           │       │   ├── LoginController.java
│           │       │   └── RegisterController.java
│           │       ├── routes --> We state our endpoints here and call methods from our controller classes as a response/
│           │       │   └── Routes.java
│           │       └── server/
│           │           └── Server.java --> Javalin is born here, tell it where our html files are and offer thymeleaf as a sacrifice
│           └── App.java
└── test/
└── za/
└── co/
├── gabos
├── persistance/
│   ├── categoryPersistance/
│   │   └── CategoryDAODbTest.java
│   ├── expensePersistance/
│   │   └── expenseDAODbTest.java
│   └── userPersistance/
│       └── UserDAODbTest.java
├── user/
│   └── UserTest.java
├── web/
│   └── controllers/
│       ├── ExpenseControllerTest.java
│       ├── LoginControllerTest.java
│       └── RegisterCoontrollerTest.java
└── routes/
└── RoutesTest.java

```
## What I've Learned

**Database**
- **JDBC connections:** To talk to a database, we first need a connection via JDBC, and the same standard works for more than just SQLite.
- **Schema design:** The schema defines the rules and structure of the database: which tables exist, their columns/fields, and their constraints. We can also seed default data (like categories) directly in it.
- **Startup order:** Always initialise the database and schema before starting the server.
- **The DAO pattern & interfaces:** Coding against the interface (e.g. `ExpenseDAO`) instead of the concrete class (`ExpenseDAODb`) means that if I ever switch from SQLite to PostgreSQL, I only have to write a new class implementing the interface—nothing in the controllers has to change.
- **Why interfaces clicked:** An interface is a contract that guarantees any class implementing it will provide all of the methods defined in it.

**Classes**
- **What is a class:** I used to get confused when people said a class is a "representation of something real." In this project, it finally clicked, our model classes (`User`, `Expense`, `Category`) represent the rows of our database tables.
- **Attributes as columns:** The class attributes mirror the fields/columns of those tables. For example, our `User` table stores details like name and email (along with login credentials), and the `User` class holds those exact attributes so Java can pass a row around as an object.

**Server & HTTP Flow**
- **No JSON serialization/deserialization needed (SSR):** With server-side rendering in Thymeleaf, Java doesn't send raw JSON back and forth. Instead, Thymeleaf calls getter methods on our Java objects directly to fill in placeholders inside the HTML templates before sending the finished page to the browser.
- **Why login uses `POST` instead of `GET`:** A `GET` request puts data right in the URL (visible in browser history and server logs). A `POST` request sends the form data inside the HTTP request body as `application/x-www-form-urlencoded` key-value pairs, which Javalin lets us read cleanly with `ctx.formParam(...)`.
- **The login process:**
    1. The user submits their credentials from the login form.
    2. The controller reads the form data and checks it against the database via the `UserDAO`.
    3. If valid, the server stores the user in the session and redirects to `/expense`, where their expenses are fetched using the user's ID (linked via a foreign key in SQLite).
- **`JSESSIONID` & cookies:** When a session starts, the server sends back a `JSESSIONID` cookie—basically a session key. On every request after that, the browser automatically attaches that cookie so the server knows which logged-in user is making the request.
- **Dependency injection (constructor injection):** Instead of controllers creating their own `new ExpenseDAODb()` inside the class, I pass the DAO interfaces in through the constructor. That keeps the classes loosely coupled and makes them much easier to test or swap out later.

**Docker and Makefile**
* I never knew the real reason for a `Makefile`, but now it makes sense: it's a way to run long, complicated terminal commands—like Docker commands—in one simple command (e.g., `make run`, which chains together building the JAR, building the Docker image, and running that image in a container). I also learned why we use `$(...)` variable placeholders instead of repeating values everywhere.
* Docker sets up the environment in which my `.jar` runs reliably—unless there are compilation errors, missing dependencies, or Claude messed up my code and Gemini is angry and doesn't want to talk anymore.
* When working with databases, I found out that a Docker container's filesystem is **ephemeral**—yes, premium English. Basically, when a new container starts, the database is fresh with no entries; while it's running (and even if you stop it), it holds that data, but once the container is removed/deleted, all the information disappears.
* I learned we can mount a **volume**: create a folder named `data`, put the database file inside it, and use `-v` in the `docker run` command to link `./data` on the host machine to `/app/data` inside the container. That way, we can use existing data and persist new entries without losing them across container restarts.

**Deployment**
* Deployment requires an environment variable for the port number. Cloud servers that host a `.jar` dynamically assign a port, so for the program to catch it, we have to read it from an environment variable.
* An environment variable is a `KEY=VALUE` pair on the OS, so when the cloud host injects the `PORT` value into the container's Alpine Linux OS (running Eclipse Temurin Java 21), `App.java` maps it to `PORT` and falls back to `5050` locally.

**Form Validation & UX**
- **Preserving user input on validation failure:** Yes—when registration fails validation, re-rendering the template wipes the form unless we explicitly send the submitted values back. The controller passes `name`, `surname`, and `email` back in the model map and binds them with `th:value` in `register.html`. The `password` field is intentionally **never** sent back for security reasons.
- **Server-side validation instead of HTML `required`:** HTML attributes like `required` only run in the browser and can be bypassed (e.g., via DevTools or `curl`). Instead, the controller validates every field on the backend after the `POST` request arrives, builds field-specific error messages, and re-renders `register.html` with those messages placed directly under each matching input.
- **Why use a `HashMap` for Thymeleaf errors?** A `Map<String, String>` lets us collect **multiple** field-specific errors in a single pass (key = field name like `"email"`, value = error message). In Thymeleaf, we check `${errors != null and errors.containsKey('email')}` and display `${errors.get('email')}` right under that field—rather than showing one generic error banner at the top of the page.

## Known Bugs / Backlog
- [ ] **Email format validation:** Relying on the browser's `type="email"` input only enforces basic client-side checks (like requiring an `@`) and stalls form submission without showing a custom app error. **Planned fix:** Add `novalidate` to the `<form>` tag and validate email format on the server inside `RegisterController` (using regex or a validator) so invalid emails render inside the existing `errors` map.

## How to Run

### Prerequisites
- **Java 21** (if running locally with Maven)
- **Maven**
- **Docker** & **Make** (recommended)

### Option 1: Docker + Makefile (Recommended)
1. Clone the repository:
   git clone https://github.com/David-S-Phillip/Expense_Tracker.git
   cd Expense_Trackers

2. Create a local data folder for Sqlite persistance
Don't stress about -p we pushing p, it just means if the data folder is already created just skip it.
```bash
mkdir -p data
```

3. Build and run the container with one command:
```bash 
 make run
```
4. Open your browser and go to http://localhost:5050

### Option 2
1. Package the project and create a .jar file
```bash
mvn clean package -DskipTests
```

2. Run the .jar file in terminal 
```bash
java -jar target/expense-tracker.jar
```

3. Open http://localhost:5050 in your browser.


## User migration 
Wow The expense tracker was such a hit it amassed and amazing amount of users, some users reporting that it made them save almost up to 50% of there monthly expenditure aka they were hit with retrenchments
But we are allowed to dream.
I was thinking what would happen if i had to integrate users from a different platform based on the same business principle and boom Blvd expenses were born, due to some business related issues and mergers GABOS international acquired there users and now have to integrate them onto our login database.
This is a opportunity to ask real business related questions 
* What happens to the old user's data ? How do we ensure there login information is not lost. 
* How does there information differ from how we already store data ? Does the csv have similar fields, are there more
* How are there passwords saved ? does it use hashing and if so how do we "regain" them meaning if they used a different hashing algortithm than ours
* Most importantly how to make it a convenient experience for the users? 
* what do we do with duplicates, where someone already has an account on both platforms?
