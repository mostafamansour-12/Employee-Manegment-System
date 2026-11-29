package gui;

import java.awt.*;
import javax.swing.*;
import io.FileHandler;
import service.AuthService;
import service.DepartmentManager;
import service.EmployeeManager;

public class LoginFrame extends JFrame {

    private JTextField txtUsername = new JTextField(15);
    private JPasswordField txtPassword = new JPasswordField(15);
    private JButton btnLogin = new JButton("Login");
    private JButton btnExit = new JButton("Exit");
    private AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Employee Management System - Login");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        JLabel lblTitle = new JLabel("Employee Management System");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        add(lblTitle, c);

        c.gridwidth = 1;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 1;
        add(new JLabel("Username:"), c);
        c.gridx = 1;
        add(txtUsername, c);

        c.gridx = 0;
        c.gridy = 2;
        add(new JLabel("Password:"), c);
        c.gridx = 1;
        add(txtPassword, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(btnLogin);
        buttons.add(btnExit);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        add(buttons, c);

        btnLogin.addActionListener(e -> onLogin());
        btnExit.addActionListener(e -> System.exit(0));

        // pressing Enter anywhere in the window clicks the Login button
        getRootPane().setDefaultButton(btnLogin);
    }

    private void onLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (authService.login(user, pass)) {
            openMainFrame();
        } else {
            JOptionPane.showMessageDialog(this, "Wrong username or password",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }

    private void openMainFrame() {
        FileHandler fileHandler = new FileHandler();
        EmployeeManager employeeManager = new EmployeeManager(fileHandler);
        DepartmentManager departmentManager = new DepartmentManager(fileHandler);

        String loadMessage = "";
        if (employeeManager.getLoadError() != null) {
            loadMessage += employeeManager.getLoadError() + "\n";
        }
        if (departmentManager.getLoadError() != null) {
            loadMessage += departmentManager.getLoadError() + "\n";
        }
        if (!loadMessage.isEmpty()) {
            JOptionPane.showMessageDialog(this, loadMessage, "File error", JOptionPane.WARNING_MESSAGE);
        }

        MainFrame mainFrame = new MainFrame(employeeManager, departmentManager);
        mainFrame.setVisible(true);
        dispose();
    }
}
