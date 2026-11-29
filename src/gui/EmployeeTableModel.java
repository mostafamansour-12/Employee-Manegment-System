package gui;

import java.util.ArrayList;
import javax.swing.table.AbstractTableModel;
import model.Employee;

public class EmployeeTableModel extends AbstractTableModel {

    private ArrayList<Employee> employees = new ArrayList<>();
    private String[] columns = {"ID", "Name", "Age", "Department", "Position", "Type", "Salary"};

    @Override
    public int getRowCount() {
        return employees.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int c) {
        return columns[c];
    }

    @Override
    public Object getValueAt(int r, int c) {
        Employee e = employees.get(r);
        switch (c) {
            case 0: return e.getId();
            case 1: return e.getName();
            case 2: return e.getAge();
            case 3: return e.getDepartment().getDepartmentName();
            case 4: return e.getPosition();
            case 5: return e.getEmployeeType();
            case 6: return String.format("%.2f", e.calculateSalary());
            default: return "";
        }
    }

    public void setEmployees(ArrayList<Employee> list) {
        employees = new ArrayList<>(list);
        fireTableDataChanged();
    }

    public Employee getEmployeeAt(int row) {
        return employees.get(row);
    }
}
