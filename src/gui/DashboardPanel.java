package gui;

import java.awt.*;
import javax.swing.*;

public class DashboardPanel extends JPanel {

    private JLabel lblWelcome = new JLabel("Welcome, Admin", SwingConstants.CENTER);
    private JButton[] buttons = new JButton[4];
    private MainFrame mainFrame;

    public DashboardPanel(MainFrame main) {
        mainFrame = main;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));

        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblWelcome.setBorder(BorderFactory.createEmptyBorder(10, 0, 30, 0));
        add(lblWelcome, BorderLayout.NORTH);

        // the text on each button and the page name it opens
        String[] texts = {"Add Employee", "View Employees", "Search / Update", "Departments"};
        String[] pages = {"add", "view", "search", "departments"};

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        for (int i = 0; i < buttons.length; i++) {
            buttons[i] = new JButton(texts[i]);
            buttons[i].setFont(new Font("SansSerif", Font.BOLD, 18));
            String page = pages[i];
            buttons[i].addActionListener(e -> onNavigate(page));
            grid.add(buttons[i]);
        }
        add(grid, BorderLayout.CENTER);
    }

    private void onNavigate(String name) {
        mainFrame.showPanel(name);
    }
}
