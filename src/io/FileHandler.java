package io;

import java.io.*;
import java.util.ArrayList;
import model.Employee;
import model.Department;

public class FileHandler {
    private String employeeFilePath = "employee.dat";
    private String departmentFilePath = "department.dat";

    public void saveEmployees(ArrayList<Employee> employees) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(employeeFilePath))) {
            out.writeObject(employees);
        }
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Employee> loadEmployees() throws IOException {
        File file = new File(employeeFilePath);
        if (!file.exists()) {
            return new ArrayList<Employee>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Employee>) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("the employee file has an unknown format");
        }
    }

    public void saveDepartments(ArrayList<Department> departments) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(departmentFilePath))) {
            out.writeObject(departments);
        }
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Department> loadDepartments() throws IOException {
        File file = new File(departmentFilePath);
        if (!file.exists()) {
            return new ArrayList<Department>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Department>) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("the department file has an unknown format");
        }
    }
}
