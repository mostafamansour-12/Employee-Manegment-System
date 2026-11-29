package gui;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import model.Department;
import model.Employee;
import model.FullTimeEmployee;
import model.PartTimeEmployee;
import service.DepartmentManager;
import service.EmployeeManager;
import service.ValidationException;
import service.Validator;

public class SearchUpdatePanel extends JPanel {

    private JTextField txtSearch = new JTextField(20);
    private JComboBox<String> cmbSearchBy = new JComboBox<>(new String[]{"Name", "ID", "Department"});
    private JTable resultTable;
    private EmployeeTableModel tableModel = new EmployeeTableModel();
    private JButton btnSearch = new JButton("Search");
    private JButton btnUpdate = new JButton("Update Employee");

    // the form that shows the selected employee
    private JTextField txtId = new JTextField(15);
    private JTextField txtName = new JTextField(15);
    private JTextField txtAge = new JTextField(15);
    private JTextField txtPosition = new JTextField(15);
    private JComboBox<Department> cmbDepartment = new JComboBox<>();
    private JLabel lblType = new JLabel("-");
    private JLabel lblSalary1 = new JLabel("Basic Salary:");
    private JLabel lblSalary2 = new JLabel("Bonus:");
    private JTextField txtSalary1 = new JTextField(15);
    private JTextField txtSalary2 = new JTextField(15);

    private Employee selectedEmployee = null;
    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    public SearchUpdatePanel(EmployeeManager em, DepartmentManager dm) {
        employeeManager = em;
        departmentManager = dm;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // top: title and search bar
        JLabel lblTitle = new JLabel("Search / Update Employee");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchRow.add(new JLabel("Search by:"));
        searchRow.add(cmbSearchBy);
        searchRow.add(txtSearch);
        searchRow.add(btnSearch);

        JPanel top = new JPanel(new BorderLayout());
        top.add(lblTitle, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // middle: results table
        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(24);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(resultTable);
        scroll.setPreferredSize(new Dimension(100, 170));
        add(scroll, BorderLayout.CENTER);

        // bottom: edit form in two columns + update button
        JPanel form = new JPanel(new GridBagLayout());
        addField(form, 0, 0, new JLabel("ID:"), txtId);
        addField(form, 0, 1, new JLabel("Full Name:"), txtName);
        addField(form, 0, 2, new JLabel("Age:"), txtAge);
        addField(form, 0, 3, new JLabel("Department:"), cmbDepartment);
        addField(form, 2, 0, new JLabel("Position:"), txtPosition);
        addField(form, 2, 1, new JLabel("Type:"), lblType);
        addField(form, 2, 2, lblSalary1, txtSalary1);
        addField(form, 2, 3, lblSalary2, txtSalary2);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonRow.add(btnUpdate);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("Selected employee"));
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttonRow, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> onSearch());
        btnUpdate.addActionListener(e -> onUpdate());
        resultTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }

    // puts "label + field" in the form: col is 0 (left side) or 2 (right side)
    private void addField(JPanel form, int col, int row, JLabel label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;

        label.setPreferredSize(new Dimension(100, 25));
        c.gridx = col;
        form.add(label, c);

        c.gridx = col + 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
    }

    private void onSearch() {
        try {
            ArrayList<Employee> results = new ArrayList<>();

            if (cmbSearchBy.getSelectedItem().equals("ID")) {
                int id = Validator.parseId(txtSearch.getText());
                Employee found = employeeManager.getEmployeeById(id);
                if (found != null) {
                    results.add(found);
                }
            } else if (cmbSearchBy.getSelectedItem().equals("Department")) {
                results = employeeManager.filterByDepartment(txtSearch.getText().trim());
            } else {
                results = employeeManager.searchByName(txtSearch.getText().trim());
            }

            clearForm();
            tableModel.setEmployees(results);

            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No employees found");
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // copies the selected row into the form
    private void onRowSelected() {
        int row = resultTable.getSelectedRow();
        if (row == -1) {
            return;
        }

        selectedEmployee = tableModel.getEmployeeAt(row);
        Employee e = selectedEmployee;

        txtId.setText(String.valueOf(e.getId()));
        txtName.setText(e.getName());
        txtAge.setText(String.valueOf(e.getAge()));
        txtPosition.setText(e.getPosition());
        lblType.setText(e.getEmployeeType());
        selectDepartment(e.getDepartment());

        if (e instanceof FullTimeEmployee) {
            FullTimeEmployee f = (FullTimeEmployee) e;
            lblSalary1.setText("Basic Salary:");
            lblSalary2.setText("Bonus:");
            txtSalary1.setText(String.valueOf(f.getBasicSalary()));
            txtSalary2.setText(String.valueOf(f.getBonus()));
        } else {
            PartTimeEmployee p = (PartTimeEmployee) e;
            lblSalary1.setText("Hourly Rate:");
            lblSalary2.setText("Hours Worked:");
            txtSalary1.setText(String.valueOf(p.getHourlyPayementRate()));
            txtSalary2.setText(String.valueOf(p.getWorkedHoursMonthly()));
        }
    }

    private void onUpdate() {
        if (selectedEmployee == null) {
            JOptionPane.showMessageDialog(this, "Please search and select an employee first");
            return;
        }

        try {
            int id = Validator.parseId(txtId.getText());
            String name = Validator.requireText(txtName.getText(), "Name");
            int age = Validator.parsePositiveInt(txtAge.getText(), "Age");
            String position = Validator.requireText(txtPosition.getText(), "Position");

            Department dept = (Department) cmbDepartment.getSelectedItem();
            if (dept == null) {
                throw new ValidationException("Please select a department");
            }

            // the type can not change, so we build the same kind of employee again
            Employee updated;
            if (selectedEmployee instanceof FullTimeEmployee) {
                double basic = Validator.parseNonNegative(txtSalary1.getText(), "Basic salary");
                double bonus = Validator.parseNonNegative(txtSalary2.getText(), "Bonus");
                updated = new FullTimeEmployee(id, name, dept, age, position, basic, bonus);
            } else {
                double rate = Validator.parseNonNegative(txtSalary1.getText(), "Hourly rate");
                double hours = Validator.parseNonNegative(txtSalary2.getText(), "Hours worked");
                updated = new PartTimeEmployee(id, name, dept, age, position, rate, hours);
            }

            employeeManager.updateEmployee(selectedEmployee.getId(), updated);
            JOptionPane.showMessageDialog(this, "Employee updated successfully");

            // show all the employees again so the table has the new data
            tableModel.setEmployees(employeeManager.getEmployee());
            clearForm();
        } catch (ValidationException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // chooses the department in the combo box that has the same ID
    private void selectDepartment(Department dept) {
        for (int i = 0; i < cmbDepartment.getItemCount(); i++) {
            if (cmbDepartment.getItemAt(i).getDepartmentId() == dept.getDepartmentId()) {
                cmbDepartment.setSelectedIndex(i);
                return;
            }
        }
        cmbDepartment.setSelectedIndex(-1);
    }

    private void clearForm() {
        selectedEmployee = null;
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtPosition.setText("");
        txtSalary1.setText("");
        txtSalary2.setText("");
        lblType.setText("-");
        cmbDepartment.setSelectedIndex(-1);
    }

    // reloads the departments and shows all the employees in the table
    public void refresh() {
        cmbDepartment.removeAllItems();
        for (Department d : departmentManager.getDepartments()) {
            cmbDepartment.addItem(d);
        }
        clearForm();
        tableModel.setEmployees(employeeManager.getEmployee());
        txtSearch.setText("");
    }
}
