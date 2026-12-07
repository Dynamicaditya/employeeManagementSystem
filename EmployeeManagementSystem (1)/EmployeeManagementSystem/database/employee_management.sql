-- =====================================================
-- Employee Management System - Database Script
-- Import with:  mysql -u root -p < database/employee_management.sql
-- =====================================================

-- 1. Create the database (only if it does not exist)
CREATE DATABASE IF NOT EXISTS employee_management;

-- 2. Use the database
USE employee_management;

-- 3. Create the employee table
CREATE TABLE IF NOT EXISTS employees (
    emp_id       INT AUTO_INCREMENT PRIMARY KEY,   -- Employee ID (auto generated)
    emp_name     VARCHAR(100)  NOT NULL,           -- Employee name
    email        VARCHAR(100)  NOT NULL UNIQUE,    -- Email (no duplicates allowed)
    phone        VARCHAR(15)   NOT NULL,           -- Phone number
    gender       VARCHAR(10)   NOT NULL,           -- Male / Female / Other
    department   VARCHAR(50)   NOT NULL,           -- e.g. IT, HR, Finance
    designation  VARCHAR(50)   NOT NULL,           -- e.g. Software Engineer
    salary       DECIMAL(10,2) NOT NULL,           -- Monthly salary
    joining_date DATE          NOT NULL            -- Date of joining
);

-- 4. Sample data (so the View page is not empty on the first run)
INSERT INTO employees (emp_name, email, phone, gender, department, designation, salary, joining_date) VALUES
('Rahul Sharma', 'rahul.sharma@example.com', '9876543210', 'Male',   'IT',        'Software Engineer', 55000.00, '2023-06-15'),
('Priya Patel',  'priya.patel@example.com',  '9123456780', 'Female', 'HR',        'HR Manager',        48000.00, '2022-03-01'),
('Amit Das',     'amit.das@example.com',     '9988776655', 'Male',   'Finance',   'Accountant',        42000.00, '2021-11-20'),
('Sneha Nayak',  'sneha.nayak@example.com',  '9090909090', 'Female', 'Marketing', 'Marketing Executive', 38000.00, '2024-01-10');
