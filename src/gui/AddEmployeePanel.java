package gui;

import java.awt.*;
import javax.swing.*;
import model.Department;
import model.Employee;
import model.FullTimeEmployee;
import model.PartTimeEmployee;
import service.DepartmentManager;
import service.EmployeeManager;
import service.ValidationException;
import service.Validator;

public class AddEmployeePanel extends JPanel {

    private JTextField txtId = new JTextField(20);
    private JTextField txtName = new JTextField(20);
    private JTextField txtAge = new JTextField(20);
    private JTextField txtPosition = new JTextField(20);
    private JComboBox<Department> cmbDepartment = new JComboBox<>();
    private JComboBox<String> cmbType = new JComboBox<>(new String[]{"Full Time", "Part Time"});

    private JTextField txtBasic = new JTextField(20);
    private JTextField txtBonus = new JTextField(20);
    private JTextField txtRate = new JTextField(20);
    private JTextField txtHours = new JTextField(20);

    private JButton btnAdd = new JButton("Add Employee");
    private JButton btnClear = new JButton("Clear");

    private JPanel fullTimePanel = new JPanel(new GridBagLayout());
    private JPanel partTimePanel = new JPanel(new GridBagLayout());

    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    public AddEmployeePanel(EmployeeManager em, DepartmentManager dm) {
        employeeManager = em;
        departmentManager = dm;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Add Employee");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(lblTitle, BorderLayout.NORTH);

        // the salary fields of each type live in their own small panel
        addRow(fullTimePanel, 0, "Basic Salary:", txtBasic);
        addRow(fullTimePanel, 1, "Bonus:", txtBonus);
        addRow(partTimePanel, 0, "Hourly Rate:", txtRate);
        addRow(partTimePanel, 1, "Hours Worked:", txtHours);

        JPanel form = new JPanel(new GridBagLayout());
        addRow(form, 0, "ID:", txtId);
        addRow(form, 1, "Full Name:", txtName);
        addRow(form, 2, "Age:", txtAge);
        addRow(form, 3, "Department:", cmbDepartment);
        addRow(form, 4, "Position:", txtPosition);
        addRow(form, 5, "Type:", cmbType);

        // both salary panels use the same spot, only one is visible at a time
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(fullTimePanel, c);
        form.add(partTimePanel, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(btnAdd);
        buttons.add(btnClear);
        c.gridy = 7;
        c.insets = new Insets(15, 5, 5, 5);
        c.fill = GridBagConstraints.NONE;
        form.add(buttons, c);

        add(form, BorderLayout.CENTER);

        cmbType.addActionListener(e -> onTypeChanged());
        btnAdd.addActionListener(e -> onAdd());
        btnClear.addActionListener(e -> clearForm());

        onTypeChanged();
        refresh();
    }

    // adds "label + field" as one row of a GridBagLayout panel
    private void addRow(JPanel panel, int row, String text, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.gridy = row;

        JLabel label = new JLabel(text);
        label.setPreferredSize(new Dimension(110, 25));
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        panel.add(label, c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
    }

    private void onTypeChanged() {
        boolean isFullTime = cmbType.getSelectedItem().equals("Full Time");
        fullTimePanel.setVisible(isFullTime);
        partTimePanel.setVisible(!isFullTime);
    }

    private void onAdd() {
        try {
            int id = Validator.parseId(txtId.getText());
            String name = Validator.requireText(txtName.getText(), "Name");
            int age = Validator.parsePositiveInt(txtAge.getText(), "Age");
            String position = Validator.requireText(txtPosition.getText(), "Position");

            Department dept = (Department) cmbDepartment.getSelectedItem();
            if (dept == null) {
                throw new ValidationException("Please select a department (add one in the Departments page first)");
            }

            Employee employee;
            if (cmbType.getSelectedItem().equals("Full Time")) {
                double basic = Validator.parseNonNegative(txtBasic.getText(), "Basic salary");
                double bonus = Validator.parseNonNegative(txtBonus.getText(), "Bonus");
                employee = new FullTimeEmployee(id, name, age, dept, position, basic, bonus);
            } else {
                double rate = Validator.parseNonNegative(txtRate.getText(), "Hourly rate");
                double hours = Validator.parseNonNegative(txtHours.getText(), "Hours worked");
                employee = new PartTimeEmployee(id, name, age, dept, position, rate, hours);
            }

            employeeManager.addEmployee(employee);
            JOptionPane.showMessageDialog(this, "Employee added successfully");
            clearForm();
        } catch (ValidationException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtPosition.setText("");
        txtBasic.setText("");
        txtBonus.setText("");
        txtRate.setText("");
        txtHours.setText("");
        cmbType.setSelectedIndex(0);
        if (cmbDepartment.getItemCount() > 0) {
            cmbDepartment.setSelectedIndex(0);
        }
    }

    // reloads the departments in the combo box
    public void refresh() {
        cmbDepartment.removeAllItems();
        for (Department d : departmentManager.getAllDepartments()) {
            cmbDepartment.addItem(d);
        }
    }
}
