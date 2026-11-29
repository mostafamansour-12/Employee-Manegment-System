package service;

import java.io.IOException;
import java.util.ArrayList;
import model.Department;
import io.FileHandler;

public class DepartmentManager {
    private ArrayList<Department> departments = new ArrayList<>();
    private FileHandler fileHandler;
    private String loadError = null;

    public DepartmentManager(FileHandler fh) {
        fileHandler = fh;
        load();
    }

    public void addDepartment(Department d) throws ValidationException {
        if (!isIdUnique(d.getDepartmentId())) {
            throw new ValidationException("Department ID " + d.getDepartmentId() + " already exists");
        }
        if (!isNameUnique(d.getDepartmentName())) {
            throw new ValidationException("Department name \"" + d.getDepartmentName() + "\" already exists");
        }
        departments.add(d);
        save();
    }

    public void deleteDepartment(int id) throws ValidationException {
        for (int i = 0; i < departments.size(); i++){
            if (departments.get(i).getDepartmentId() == id){
                departments.remove(i);
                save();
                return;
            }
        }
        throw new ValidationException("Department ID " + id + " not found");
    }

    public boolean isIdUnique(int id){
        for(Department d : departments){
            if (d.getDepartmentId() == id){
            return false;
            }
        }
        return true;
    }

    public boolean isNameUnique(String name){
        for(Department d : departments){
            if (d.getDepartmentName().equalsIgnoreCase(name)){
            return false;
            }
        }
        return true;
    }

    private void save() throws ValidationException {
        try {
            fileHandler.saveDepartments(departments);
        } catch (IOException e) {
            throw new ValidationException("Could not save the department data: " + e.getMessage());
        }
    }

    private void load(){
        try {
            departments = fileHandler.loadDepartments();
        } catch (IOException e) {
            departments = new ArrayList<>();
            loadError = "Could not load the department data, starting with an empty list: " + e.getMessage();
        }
    }

    public String getLoadError() {
        return loadError;
    }

    public ArrayList<Department> getDepartments() {
        return departments;
    }
}
