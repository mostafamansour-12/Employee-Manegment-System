package gui;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import model.Department;
import model.Employee;
import service.DepartmentManager;
import service.EmployeeManager;
import service.ValidationException;

public class ViewEmployeesPanel extends JPanel {

    private JTable table;
    private EmployeeTableModel tableModel = new EmployeeTableModel();
    private JComboBox<String> cmbFilter = new JComboBox<>();
    private JButton btnDelete = new JButton("Delete Selected");
    private JButton btnRefresh = new JButton("Refresh");
    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    // true while we are refilling the combo box, so it does not trigger onFilter()
    private boolean loadingFilter = false;

    public ViewEmployeesPanel(EmployeeManager em, DepartmentManager dm) {
        employeeManager = em;
        departmentManager = dm;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("View Employees");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterRow.add(new JLabel("Filter by department:"));
        filterRow.add(cmbFilter);

        JPanel top = new JPanel(new BorderLayout());
        top.add(lblTitle, BorderLayout.NORTH);
        top.add(filterRow, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottom.add(btnRefresh);
        bottom.add(btnDelete);
        add(bottom, BorderLayout.SOUTH);

        cmbFilter.addActionListener(e -> {
            if (!loadingFilter) {
                onFilter();
            }
        });
        btnRefresh.addActionListener(e -> refresh());
        btnDelete.addActionListener(e -> onDelete());

        refresh();
    }

    public void refresh() {
        // remember what was selected, then rebuild the list of departments
        Object oldSelection = cmbFilter.getSelectedItem();

        loadingFilter = true;
        cmbFilter.removeAllItems();
        cmbFilter.addItem("All");
        for (Department d : departmentManager.getDepartments()) {
            cmbFilter.addItem(d.getDepartmentName());
        }
        if (oldSelection != null) {
            cmbFilter.setSelectedItem(oldSelection);
        }
        loadingFilter = false;

        onFilter();
    }

    private void onFilter() {
        String selected = (String) cmbFilter.getSelectedItem();
        ArrayList<Employee> list;
        if (selected == null || selected.equals("All")) {
            list = employeeManager.getEmployee();
        } else {
            list = employeeManager.filterByDepartment(selected);
        }
        tableModel.setEmployees(list);
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee first");
            return;
        }

        Employee e = tableModel.getEmployeeAt(row);
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + e.getName() + " (ID " + e.getId() + ")?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                employeeManager.deleteEmployee(e.getId());
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            onFilter();
        }
    }
}
