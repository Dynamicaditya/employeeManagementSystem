# Interview Guide - Employee Management System

## 1. Simple Project Explanation (say this in 30 seconds)
"My project is an Employee Management System. It lets an admin add, view, update, delete and search
employees. The pages are built with HTML and CSS. The backend is written in Core Java and talks to a
MySQL database using JDBC. Java runs a small built-in web server, so the HTML pages can send requests
to Java without using Tomcat, Servlets or any framework."

## 2. Project Objectives
* Practise Core Java, JDBC and MySQL together in one working project.
* Implement the four CRUD operations (Create, Read, Update, Delete) plus Search.
* Learn how a frontend and a backend communicate over HTTP.
* Replace paper/Excel records with a simple, organised database.
* Follow clean structure: model, DAO, connection and handler classes.

## 3. Technologies Used
| Technology | Why it is used |
|------------|----------------|
| HTML | Structure of the pages (forms, tables) |
| CSS | Colours, layout, responsive design |
| JavaScript (small) | `fetch()` sends requests from the page to Java |
| Core Java | All business logic and the web server |
| `com.sun.net.httpserver` | Web server built into the JDK (no Tomcat) |
| JDBC | Java API to run SQL on a database |
| MySQL | Stores the employee data |

## 4. Explanation of Each Java File
| File | Purpose |
|------|---------|
| `Main.java` | Entry point. Tests the DB connection, starts the HTTP server, registers the two handlers. |
| `Employee.java` | Model (POJO). Holds one employee's data with getters/setters. Has `toJson()` to send data to the browser. |
| `DBConnection.java` | JDBC connection code. Reads `config/db.properties`, loads the MySQL driver, returns a `Connection`. |
| `EmployeeDAO.java` | Data Access Object. Contains all SQL: add, getAll, getById, update, delete using `PreparedStatement`. |
| `ApiHandler.java` | Receives `/api/...` requests, validates input, calls the DAO, replies with JSON. |
| `StaticFileHandler.java` | Sends HTML, CSS and JS files from the `web` folder to the browser. |

Request flow example (Add Employee):
`add.html form -> fetch POST /api/employee/add -> ApiHandler.buildEmployee() validates -> EmployeeDAO.addEmployee() runs INSERT -> JSON {"success":true} -> page shows green message`

## 5. Database Explanation
* Database: `employee_management`; table: `employees`.

| Column | Type | Notes |
|--------|------|-------|
| emp_id | INT | PRIMARY KEY, AUTO_INCREMENT |
| emp_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(100) | NOT NULL, UNIQUE |
| phone | VARCHAR(15) | NOT NULL (string so leading zeros are kept) |
| gender | VARCHAR(10) | NOT NULL |
| department | VARCHAR(50) | NOT NULL |
| designation | VARCHAR(50) | NOT NULL |
| salary | DECIMAL(10,2) | NOT NULL (exact money values) |
| joining_date | DATE | NOT NULL |

* The primary key uniquely identifies each employee. The UNIQUE constraint on email stops duplicates.

## 6. Interview Questions and Answers

**Q1. What is JDBC?**
JDBC (Java Database Connectivity) is a Java API that lets Java programs connect to a database, run SQL queries and read results.

**Q2. What are the steps to connect Java to MySQL using JDBC?**
(1) Add the MySQL connector jar. (2) Load the driver (`Class.forName`). (3) Create a connection with `DriverManager.getConnection(url, user, password)`. (4) Create a `PreparedStatement`. (5) Execute it. (6) Process the `ResultSet`. (7) Close resources (I use try-with-resources).

**Q3. Why did you use PreparedStatement instead of Statement?**
It prevents SQL injection because values are sent separately through `?` placeholders, and it is cleaner and can be faster for repeated queries.

**Q4. What is the difference between `executeQuery()` and `executeUpdate()`?**
`executeQuery()` runs SELECT and returns a `ResultSet`. `executeUpdate()` runs INSERT, UPDATE or DELETE and returns the number of affected rows.

**Q5. What is a DAO class and why do you use it?**
DAO (Data Access Object) keeps all database code in one class. The rest of the program does not need to know SQL, so the code is organised and easy to change.

**Q6. How does your HTML frontend connect to the Java backend?**
HTML cannot call Java directly. My Java program starts a small HTTP server (`HttpServer` from the JDK). The pages use JavaScript `fetch()` to send HTTP requests to URLs like `/api/employees`; Java handles them with JDBC and replies with JSON.

**Q7. Why did you not use Tomcat or Spring Boot?**
To keep the project simple and to show how things work underneath. The JDK already has a basic HTTP server, which is enough for this project. In a larger real application I would use Spring Boot.

**Q8. What are primary key and unique key in your table?**
`emp_id` is the primary key: unique, not null, one per table, and auto-incremented. `email` has a UNIQUE constraint: no two employees can share an email, but it is not the primary key.

**Q9. How do you handle errors and validation?**
Browser form attributes (`required`, `pattern`) give quick feedback. In Java, `ApiHandler` checks required fields, email format, 10-digit phone, positive salary and date format and throws `IllegalArgumentException`. `SQLException` is caught too, and MySQL error code 1062 shows a "duplicate email" message.

**Q10. How could you improve this project?**
Add login and roles, password-protected admin, pagination and sorting, connection pooling, a JSON library such as Jackson/Gson, unit tests, and later move to Spring Boot with a React/Angular frontend.

### Bonus questions
* **What is a ResultSet?** An object that holds the rows returned by a SELECT; `rs.next()` moves to the next row.
* **Why try-with-resources?** It closes the Connection/Statement/ResultSet automatically, even if an error happens.
* **What is JSON?** A lightweight text format for data, e.g. `{"empId":1,"empName":"Rahul"}`.
* **GET vs POST?** GET reads data (data in URL); POST sends data in the request body (add/update/delete).
* **What is CRUD?** Create, Read, Update, Delete: the four basic database operations.
