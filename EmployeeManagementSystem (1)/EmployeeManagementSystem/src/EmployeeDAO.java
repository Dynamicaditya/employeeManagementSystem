import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * EmployeeDAO.java  (DAO = Data Access Object)
 * All SQL queries live here. Each method does one database job (CRUD):
 *   Create -> addEmployee      Read   -> getAllEmployees, getEmployeeById
 *   Update -> updateEmployee   Delete -> deleteEmployee
 * We use PreparedStatement (the "?" placeholders) to keep queries safe from SQL injection.
 */
public class EmployeeDAO {

    // 1. ADD a new employee. Returns true if the row was inserted.
    public boolean addEmployee(Employee emp) throws SQLException {
        String sql = "INSERT INTO employees (emp_name, email, phone, gender, department, designation, salary, joining_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emp.getEmpName());
            ps.setString(2, emp.getEmail());
            ps.setString(3, emp.getPhone());
            ps.setString(4, emp.getGender());
            ps.setString(5, emp.getDepartment());
            ps.setString(6, emp.getDesignation());
            ps.setDouble(7, emp.getSalary());
            ps.setDate(8, Date.valueOf(emp.getJoiningDate()));   // "2024-05-20" -> SQL date

            return ps.executeUpdate() > 0;   // executeUpdate returns number of rows changed
        }
    }

    // 2. VIEW all employees
    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY emp_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {                 // go through each row
                list.add(rowToEmployee(rs));
            }
        }
        return list;
    }

    // 3. SEARCH one employee by ID. Returns null if not found.
    public Employee getEmployeeById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE emp_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rowToEmployee(rs);
                }
            }
        }
        return null;
    }

    // 4. UPDATE an existing employee (found by emp_id)
    public boolean updateEmployee(Employee emp) throws SQLException {
        String sql = "UPDATE employees SET emp_name=?, email=?, phone=?, gender=?, department=?, "
                   + "designation=?, salary=?, joining_date=? WHERE emp_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emp.getEmpName());
            ps.setString(2, emp.getEmail());
            ps.setString(3, emp.getPhone());
            ps.setString(4, emp.getGender());
            ps.setString(5, emp.getDepartment());
            ps.setString(6, emp.getDesignation());
            ps.setDouble(7, emp.getSalary());
            ps.setDate(8, Date.valueOf(emp.getJoiningDate()));
            ps.setInt(9, emp.getEmpId());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. DELETE an employee by ID
    public boolean deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE emp_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Helper: converts the current row of a ResultSet into an Employee object
    private Employee rowToEmployee(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setEmpId(rs.getInt("emp_id"));
        emp.setEmpName(rs.getString("emp_name"));
        emp.setEmail(rs.getString("email"));
        emp.setPhone(rs.getString("phone"));
        emp.setGender(rs.getString("gender"));
        emp.setDepartment(rs.getString("department"));
        emp.setDesignation(rs.getString("designation"));
        emp.setSalary(rs.getDouble("salary"));
        emp.setJoiningDate(rs.getDate("joining_date").toString());   // yyyy-MM-dd
        return emp;
    }
}
