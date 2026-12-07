/**
 * Employee.java
 * A simple model class (also called POJO / Bean).
 * One object of this class = one row of the "employees" table.
 */
public class Employee {

    private int empId;
    private String empName;
    private String email;
    private String phone;
    private String gender;
    private String department;
    private String designation;
    private double salary;
    private String joiningDate;   // stored as text in yyyy-MM-dd format

    // Empty constructor
    public Employee() {
    }

    // Constructor with all fields
    public Employee(int empId, String empName, String email, String phone, String gender,
                    String department, String designation, double salary, String joiningDate) {
        this.empId = empId;
        this.empName = empName;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    // ---------- Getters and Setters ----------
    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }

    public String getEmpName() { return empName; }
    public void setEmpName(String empName) { this.empName = empName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getJoiningDate() { return joiningDate; }
    public void setJoiningDate(String joiningDate) { this.joiningDate = joiningDate; }

    /**
     * Converts this employee into a JSON text, e.g. {"empId":1,"empName":"Rahul",...}
     * The browser (JavaScript) understands JSON, so this is how Java talks to the page.
     */
    public String toJson() {
        return "{"
                + "\"empId\":" + empId + ","
                + "\"empName\":\"" + escape(empName) + "\","
                + "\"email\":\"" + escape(email) + "\","
                + "\"phone\":\"" + escape(phone) + "\","
                + "\"gender\":\"" + escape(gender) + "\","
                + "\"department\":\"" + escape(department) + "\","
                + "\"designation\":\"" + escape(designation) + "\","
                + "\"salary\":" + salary + ","
                + "\"joiningDate\":\"" + escape(joiningDate) + "\""
                + "}";
    }

    // Makes text safe to put inside JSON (handles quotes and backslashes)
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
