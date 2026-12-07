# Employee Management System

A simple beginner-friendly project built with **HTML, CSS, Core Java, JDBC and MySQL**.
No Tomcat, no Eclipse, no JSP/Servlets, no Spring. Just plain Java.

## Features
1. Add Employee
2. View All Employees
3. Update Employee Details
4. Delete Employee
5. Search Employee by ID

Stored details: Employee ID, Name, Email, Phone, Gender, Department, Designation, Salary, Joining Date.

---

## How the HTML pages connect to Java (important)

Plain HTML/CSS files **cannot** talk to Java or MySQL on their own. A browser can only
show pages and send HTTP requests. So this project does the following:

```
 Browser (HTML + CSS + JavaScript fetch)
        |   HTTP request, e.g.  POST /api/employee/add
        v
 Java program  (Main.java starts a small web server built into the JDK)
        |   ApiHandler.java -> EmployeeDAO.java -> JDBC
        v
 MySQL database  (employee_management)
```

* Java has a **built-in tiny web server** (`com.sun.net.httpserver.HttpServer`). It is part of
  the JDK, so there is nothing extra to install and no Tomcat is needed.
* The server does two jobs: it **serves the HTML/CSS/JS files** from the `web` folder, and it
  **answers `/api/...` requests** by running JDBC code and sending JSON back.
* The pages use JavaScript `fetch()` to call those `/api/...` URLs.

> Always open the site through `http://localhost:8080`. Do not double-click the HTML files,
> because then there is no Java server behind them.

---

## Folder Structure

```
EmployeeManagementSystem/
|-- README.md
|-- run.bat                      (compile + run on Windows)
|-- run.sh                       (compile + run on Mac/Linux)
|-- config/
|   |-- db.properties            (MySQL URL, user, password, port)
|-- database/
|   |-- employee_management.sql  (import this into MySQL)
|-- lib/
|   |-- PUT_MYSQL_JAR_HERE.txt   (put mysql-connector-j jar here)
|-- src/
|   |-- Main.java                (starts the server)
|   |-- ApiHandler.java          (handles /api requests, validation)
|   |-- StaticFileHandler.java   (serves HTML/CSS/JS files)
|   |-- Employee.java            (model class)
|   |-- EmployeeDAO.java         (all SQL queries using JDBC)
|   |-- DBConnection.java        (JDBC connection code)
|-- web/
|   |-- index.html  add.html  view.html  update.html  search.html
|   |-- css/style.css
|   |-- js/app.js
|-- docs/
    |-- INTERVIEW_GUIDE.md
```

---

## Requirements
* **JDK 11 or higher** (check with `javac -version`)
* **MySQL Server 8.x** (running) and the `mysql` command or MySQL Workbench
* **MySQL Connector/J** jar file (JDBC driver) - free download
* Any browser. Any text editor (VS Code, Notepad++, etc.) or just Notepad.

---

## Setup Steps

### Step 1 - Create the database
Option A (command line), from inside the `EmployeeManagementSystem` folder:
```
mysql -u root -p < database/employee_management.sql
```
Option B (MySQL Workbench): open `database/employee_management.sql` -> click the lightning (Run) button.

This creates the database `employee_management`, the `employees` table, and 4 sample employees.

### Step 2 - Download the JDBC driver
1. Download **Connector/J** (Platform Independent) from https://dev.mysql.com/downloads/connector/j/
2. Copy the file `mysql-connector-j-x.x.x.jar` into the `lib` folder.

### Step 3 - Set your MySQL password (JDBC configuration)
Open `config/db.properties` and change the values to match your MySQL:
```
db.url=jdbc:mysql://localhost:3306/employee_management
db.user=root
db.password=YOUR_PASSWORD
server.port=8080
```

### Step 4 - Run the project
* **Windows:** double-click `run.bat`
* **Mac/Linux:** `./run.sh`

Manual way (any OS), from the project folder:
```
javac -d out src/*.java
java -cp "out;lib/*" Main        (Windows)
java -cp "out:lib/*" Main        (Mac/Linux)
```

You should see:
```
[OK] Connected to MySQL database.
[OK] Server started.
     Open your browser and go to:  http://localhost:8080
```

### Step 5 - Open the website
Go to **http://localhost:8080** in your browser. Press `Ctrl + C` in the terminal to stop.

---

## API URLs (used by the pages)

| Method | URL                    | What it does          |
|--------|------------------------|-----------------------|
| GET    | /api/employees         | List all employees    |
| GET    | /api/employee?id=1     | Get one employee      |
| POST   | /api/employee/add      | Add employee          |
| POST   | /api/employee/update   | Update employee       |
| POST   | /api/employee/delete   | Delete employee       |

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `javac is not recognized` | Install a JDK (not just a JRE) and add it to PATH. |
| `MySQL driver not found` | The connector jar is missing from the `lib` folder. |
| `Access denied for user 'root'` | Wrong password in `config/db.properties`. |
| `Unknown database 'employee_management'` | Run the SQL file (Step 1). |
| `Communications link failure` | MySQL is not running, or the port is not 3306. |
| `Address already in use` | Change `server.port` in `db.properties` (e.g. 8081). |
| Pages open but show "server not reachable" | You opened the HTML file directly. Use http://localhost:8080 |
| `Could not read config/db.properties` | Run from the project's main folder (use run.bat / run.sh). |

---

## Notes
* Validation is done in Java (`ApiHandler.buildEmployee`) and by the browser form: required fields,
  email format, 10-digit phone, positive salary, valid date, unique email.
* Employee ID is auto-generated by MySQL (`AUTO_INCREMENT`).
* This is a learning project: there is no login system.
