package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Department;
import service.DepartmentManager;
import service.EmployeeManager;
import service.ValidationException;
import service.Validator;

public class DepartmentPanel extends JPanel {

    private JTextField txtDeptId = new JTextField(8);
    private JTextField txtDeptName = new JTextField(20);
    private JTable deptTable;
    private DefaultTableModel tableModel;
    private JButton btnAdd = new JButton("Add Department");
    private JButton btnDelete = new JButton("Delete Selected");
    private DepartmentManager departmentManager;
    private EmployeeManager employeeManager;

    public DepartmentPanel(DepartmentManager dm, EmployeeManager em) {
        departmentManager = dm;
        employeeManager = em;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Departments");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        // row with the two text fields and the Add button
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.add(new JLabel("ID:"));
        form.add(txtDeptId);
        form.add(new JLabel("Name:"));
        form.add(txtDeptName);
        form.add(btnAdd);

        JPanel top = new JPanel(new BorderLayout());
        top.add(lblTitle, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // table that is not editable by typing in the cells
        tableModel = new DefaultTableModel(new String[] { "ID", "Name" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deptTable = new JTable(tableModel);
        deptTable.setRowHeight(24);
        deptTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(deptTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> onAdd());
        btnDelete.addActionListener(e -> onDelete());

        refresh();
    }

    private void onAdd() {
        try {
            int id = Validator.parseId(txtDeptId.getText());
            String name = Validator.requireText(txtDeptName.getText(), "Department name");

            departmentManager.addDepartment(new Department(id, name));

            txtDeptId.setText("");
            txtDeptName.setText("");
            refresh();
        } catch (ValidationException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        int row = deptTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department first");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        // a department that still has employees can not be deleted
        if (employeeManager.isDepartmentUsed(id)) {
            JOptionPane.showMessageDialog(this,
                    "The department \"" + name + "\" still has employees.\nMove or delete them first.",
                    "Cannot delete", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete the department \"" + name + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            try {
                departmentManager.deleteDepartment(id);
                refresh();
            } catch (ValidationException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Department d : departmentManager.getDepartments()) {
            tableModel.addRow(new Object[] { d.getDepartmentId(), d.getDepartmentName() });
        }
    }
}
