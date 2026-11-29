package service;

import java.io.IOException;
import java.util.ArrayList;
import model.Employee;
import io.FileHandler;

public class EmployeeManager {
    private ArrayList<Employee> employee = new ArrayList<>();
    private FileHandler fileHandler;
    private String loadError = null;

    public EmployeeManager(FileHandler fh) {
        fileHandler = fh;
        load();
    }

    public void addEmployee(Employee e) throws ValidationException {
        if (!isIdUnique(e.getId())){
            throw new ValidationException("Employee ID " + e.getId() + " already exists");
        }
        employee.add(e);
        save();
    }

    public boolean deleteEmployee(int id) throws ValidationException {
        for (int i = 0; i < employee.size(); i++){
            if (employee.get(i).getId() == id){
                employee.remove(i);
                save();
                return true;
            }
        }
        return false;
    }

    public void updateEmployee(int oldId, Employee e) throws ValidationException {
        int index = -1;
        for (int i = 0; i < employee.size(); i++) {
            if (employee.get(i).getId() == oldId) {
                index = i;
            }
        }
        if (index == -1) {
            throw new ValidationException("Employee with ID " + oldId + " was not found");
        }
        if (e.getId() != oldId && !isIdUnique(e.getId())) {
            throw new ValidationException("Employee ID " + e.getId() + " already exists");
        }
        employee.set(index, e);
        save();
    }

    public Employee getEmployeeById(int id){
        for (Employee e : employee){
            if (e.getId() == id){
                return e;
            }
        }
        return null;
    }

    public ArrayList<Employee> searchByName(String name){
        ArrayList<Employee> filteredEmployees = new ArrayList<>();
        for (Employee e : employee){
            if (e.getName().toLowerCase().contains(name.toLowerCase())){
                filteredEmployees.add(e);
            }
        }
        return filteredEmployees;
    }

    // the department name is compared without caring about upper/lower case
    public ArrayList<Employee> filterByDepartment(String departmentName){
        ArrayList<Employee> filteredEmployees = new ArrayList<>();
        for (Employee e : employee){
            if (e.getDepartment().getDepartmentName().equalsIgnoreCase(departmentName)){
                filteredEmployees.add(e);
            }
        }
        return filteredEmployees;
    }

    // true if at least one employee works in this department
    public boolean isDepartmentUsed(int departmentId){
        for (Employee e : employee){
            if (e.getDepartment().getDepartmentId() == departmentId){
                return true;
            }
        }
        return false;
    }

    public boolean isIdUnique(int id){
        for(Employee e : employee){
            if (e.getId() == id){
            return false;
            }
        }
        return true;
    }

    private void save() throws ValidationException {
        try {
            fileHandler.saveEmployees(employee);
        } catch (IOException e) {
            throw new ValidationException("Could not save the employee data: " + e.getMessage());
        }
    }

    private void load(){
        try {
            employee = fileHandler.loadEmployees();
        } catch (IOException e) {
            employee = new ArrayList<>();
            loadError = "Could not load the employee data, starting with an empty list: " + e.getMessage();
        }
    }
    
    public String getLoadError() {
        return loadError;
    }

    public ArrayList<Employee> getEmployee() {
        return employee;
    }
}
