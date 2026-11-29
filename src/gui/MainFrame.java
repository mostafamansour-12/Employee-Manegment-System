package gui;

import java.awt.*;
import javax.swing.*;
import service.DepartmentManager;
import service.EmployeeManager;

public class MainFrame extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);
    private EmployeeManager employeeManager;
    private DepartmentManager departmentManager;

    private AddEmployeePanel addPanel;
    private ViewEmployeesPanel viewPanel;
    private SearchUpdatePanel searchPanel;
    private DepartmentPanel departmentPanel;

    public MainFrame(EmployeeManager em, DepartmentManager dm) {
        employeeManager = em;
        departmentManager = dm;

        setTitle("Employee Management System");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // top bar with the title, Home and Logout buttons
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel lblTitle = new JLabel("Employee Management System");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        topBar.add(lblTitle, BorderLayout.WEST);

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnHome = new JButton("Home");
        JButton btnLogout = new JButton("Logout");
        topButtons.add(btnHome);
        topButtons.add(btnLogout);
        topBar.add(topButtons, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        btnHome.addActionListener(e -> showPanel("dashboard"));
        btnLogout.addActionListener(e -> logout());

        // create every page and add it to the CardLayout with a name
        addPanel = new AddEmployeePanel(employeeManager, departmentManager);
        viewPanel = new ViewEmployeesPanel(employeeManager, departmentManager);
        searchPanel = new SearchUpdatePanel(employeeManager, departmentManager);
        departmentPanel = new DepartmentPanel(departmentManager, employeeManager);

        contentPanel.add(new DashboardPanel(this), "dashboard");
        contentPanel.add(addPanel, "add");
        contentPanel.add(viewPanel, "view");
        contentPanel.add(searchPanel, "search");
        contentPanel.add(departmentPanel, "departments");
        add(contentPanel, BorderLayout.CENTER);

        showPanel("dashboard");
    }

    public void showPanel(String name) {
        // reload the data of the page before showing it
        if (name.equals("add")) {
            addPanel.refresh();
        } else if (name.equals("view")) {
            viewPanel.refresh();
        } else if (name.equals("search")) {
            searchPanel.refresh();
        } else if (name.equals("departments")) {
            departmentPanel.refresh();
        }
        cardLayout.show(contentPanel, name);
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
