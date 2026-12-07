import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ApiHandler.java
 * This is the "bridge" between the HTML pages and Java.
 * The browser (JavaScript fetch) sends a request to a URL such as /api/employees.
 * This class reads the request, calls EmployeeDAO (JDBC), and sends the result back as JSON.
 *
 * URLs handled:
 *   GET  /api/employees          -> all employees
 *   GET  /api/employee?id=5      -> one employee
 *   POST /api/employee/add       -> add employee
 *   POST /api/employee/update    -> update employee
 *   POST /api/employee/delete    -> delete employee
 */
public class ApiHandler implements HttpHandler {

    private final EmployeeDAO dao = new EmployeeDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();       // e.g. /api/employees
        String method = exchange.getRequestMethod();            // GET or POST
        String json;

        try {
            if (path.equals("/api/employees") && method.equals("GET")) {
                json = allEmployees();

            } else if (path.equals("/api/employee") && method.equals("GET")) {
                Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
                json = oneEmployee(query);

            } else if (path.equals("/api/employee/add") && method.equals("POST")) {
                json = addEmployee(parseForm(readBody(exchange)));

            } else if (path.equals("/api/employee/update") && method.equals("POST")) {
                json = updateEmployee(parseForm(readBody(exchange)));

            } else if (path.equals("/api/employee/delete") && method.equals("POST")) {
                json = deleteEmployee(parseForm(readBody(exchange)));

            } else {
                json = message(false, "Unknown request: " + method + " " + path);
            }

        } catch (IllegalArgumentException e) {
            // Wrong input typed by the user (empty name, bad email, etc.)
            json = message(false, e.getMessage());

        } catch (SQLException e) {
            // Database problems
            if (e.getErrorCode() == 1062) {        // 1062 = duplicate value in a UNIQUE column
                json = message(false, "This email already exists. Use a different email.");
            } else {
                json = message(false, "Database error: " + e.getMessage());
            }
        }

        sendJson(exchange, json);
    }

    // ---------------- One method per feature ----------------

    private String allEmployees() throws SQLException {
        List<Employee> list = dao.getAllEmployees();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i).toJson());
        }
        sb.append("]");
        return sb.toString();
    }

    private String oneEmployee(Map<String, String> data) throws SQLException {
        int id = readId(data);
        Employee emp = dao.getEmployeeById(id);
        if (emp == null) {
            return message(false, "No employee found with ID " + id);
        }
        return "{\"success\":true,\"employee\":" + emp.toJson() + "}";
    }

    private String addEmployee(Map<String, String> data) throws SQLException {
        Employee emp = buildEmployee(data);
        dao.addEmployee(emp);
        return message(true, "Employee added successfully.");
    }

    private String updateEmployee(Map<String, String> data) throws SQLException {
        Employee emp = buildEmployee(data);
        emp.setEmpId(readId(data));
        boolean updated = dao.updateEmployee(emp);
        return updated ? message(true, "Employee updated successfully.")
                       : message(false, "No employee found with ID " + emp.getEmpId());
    }

    private String deleteEmployee(Map<String, String> data) throws SQLException {
        int id = readId(data);
        boolean deleted = dao.deleteEmployee(id);
        return deleted ? message(true, "Employee deleted successfully.")
                       : message(false, "No employee found with ID " + id);
    }

    // ---------------- Helper methods ----------------

    // Reads the "id" value and checks that it is a number
    private int readId(Map<String, String> data) {
        try {
            return Integer.parseInt(data.getOrDefault("id", "").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid numeric Employee ID.");
        }
    }

    // Creates an Employee object from form data and validates every field
    private Employee buildEmployee(Map<String, String> data) {
        Employee emp = new Employee();

        emp.setEmpName(required(data, "name", "Name"));
        emp.setEmail(required(data, "email", "Email"));
        emp.setPhone(required(data, "phone", "Phone number"));
        emp.setGender(required(data, "gender", "Gender"));
        emp.setDepartment(required(data, "department", "Department"));
        emp.setDesignation(required(data, "designation", "Designation"));

        if (!emp.getEmail().contains("@") || !emp.getEmail().contains(".")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!emp.getPhone().matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Phone number must have exactly 10 digits.");
        }

        try {
            double salary = Double.parseDouble(required(data, "salary", "Salary"));
            if (salary <= 0) {
                throw new IllegalArgumentException("Salary must be greater than 0.");
            }
            emp.setSalary(salary);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Salary must be a number.");
        }

        try {
            String date = required(data, "joiningDate", "Joining date");
            LocalDate.parse(date);               // throws an error if the date is not yyyy-MM-dd
            emp.setJoiningDate(date);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Joining date must be a valid date.");
        }

        return emp;
    }

    // Gets a field and makes sure it is not empty
    private String required(Map<String, String> data, String key, String label) {
        String value = data.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    // Reads the whole body of a POST request as text
    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    // Converts "name=Rahul&email=r%40x.com" into a Map: {name=Rahul, email=r@x.com}
    private Map<String, String> parseForm(String text) {
        Map<String, String> map = new HashMap<>();
        if (text == null || text.isEmpty()) {
            return map;
        }
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    // Builds a small JSON message like {"success":true,"message":"Done"}
    private String message(boolean success, String text) {
        return "{\"success\":" + success + ",\"message\":\"" + Employee.escape(text) + "\"}";
    }

    // Sends the JSON text back to the browser
    private void sendJson(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
