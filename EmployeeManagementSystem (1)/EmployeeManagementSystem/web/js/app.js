/* =====================================================
   app.js - small helper functions used by every page.
   The pages talk to the Java server with fetch().
   ===================================================== */

// Sends a GET request to Java and returns the JSON answer
async function getData(url) {
    const response = await fetch(url);
    return response.json();
}

// Sends a POST request (form data) to Java and returns the JSON answer
async function postData(url, data) {
    const response = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(data)      // turns {a:1,b:2} into "a=1&b=2"
    });
    return response.json();
}

// Shows a green (success) or red (error) message box
function showMessage(text, isSuccess) {
    const box = document.getElementById("message");
    box.textContent = text;
    box.className = "message " + (isSuccess ? "success" : "error");
}

// Reads all form fields into a simple object
function readForm(formId) {
    const form = document.getElementById(formId);
    return Object.fromEntries(new FormData(form).entries());
}

// Makes text safe before putting it inside HTML (prevents broken layout / XSS)
function safe(text) {
    const div = document.createElement("div");
    div.textContent = text;
    return div.innerHTML;
}

// Formats a salary number like 55000 -> 55,000.00
function formatSalary(value) {
    return Number(value).toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

// Common form fields (used by Add and Update pages) - keeps the HTML short
function employeeFields() {
    return `
        <div class="form-group"><label for="name">Full Name</label>
            <input type="text" id="name" name="name" required></div>
        <div class="form-group"><label for="email">Email</label>
            <input type="email" id="email" name="email" required></div>
        <div class="form-group"><label for="phone">Phone Number (10 digits)</label>
            <input type="text" id="phone" name="phone" pattern="[0-9]{10}" maxlength="10" required></div>
        <div class="form-group"><label for="gender">Gender</label>
            <select id="gender" name="gender" required>
                <option value="">-- Select --</option>
                <option>Male</option><option>Female</option><option>Other</option>
            </select></div>
        <div class="form-group"><label for="department">Department</label>
            <select id="department" name="department" required>
                <option value="">-- Select --</option>
                <option>IT</option><option>HR</option><option>Finance</option>
                <option>Marketing</option><option>Sales</option><option>Operations</option>
            </select></div>
        <div class="form-group"><label for="designation">Designation</label>
            <input type="text" id="designation" name="designation" required></div>
        <div class="form-group"><label for="salary">Salary (per month)</label>
            <input type="number" id="salary" name="salary" min="1" step="0.01" required></div>
        <div class="form-group"><label for="joiningDate">Joining Date</label>
            <input type="date" id="joiningDate" name="joiningDate" required></div>`;
}

// Puts an employee's values into the form fields (used by Update page)
function fillForm(emp) {
    document.getElementById("name").value = emp.empName;
    document.getElementById("email").value = emp.email;
    document.getElementById("phone").value = emp.phone;
    document.getElementById("gender").value = emp.gender;
    document.getElementById("department").value = emp.department;
    document.getElementById("designation").value = emp.designation;
    document.getElementById("salary").value = emp.salary;
    document.getElementById("joiningDate").value = emp.joiningDate;
}
