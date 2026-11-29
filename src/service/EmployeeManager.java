package service;

import java.util.ArrayList;
import model.Employee;
import io.FileHandler;

public class EmployeeManager {
    private ArrayList<Employee> employee = new ArrayList<>();
    private FileHandler fileHandler;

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

    public boolean deleteEmployee(int id){
        for (int i = 0; i < employee.size(); i++){
            if (employee.get(i).getId() == id){
                employee.remove(i);
                save();
                return true;
            }
        }
        return false;
    }

    public void updateEmployee(int oldId, Employee e) throws ValidationException{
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

    public ArrayList<Employee> filterByDepartment(String departmentName){
        ArrayList<Employee> filteredEmployees = new ArrayList<>();
        for (Employee e : employee){
            if (e.getDepartment().getDepartmentName().equals(departmentName)){
                filteredEmployees.add(e);
            }
        }
        return filteredEmployees;
    }

    public boolean isIdUnique(int id){
        for(Employee e : employee){
            if (e.getId() == id){
            return false;
            }
        }
        return true;
    }

    private void save(){
        fileHandler.saveEmployees(employee);
    }

    private void load(){
        employee = fileHandler.loadEmployees();
    }

    public ArrayList<Employee> getEmployee() {
        return employee;
    }
}
