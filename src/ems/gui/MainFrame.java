package ems.gui;

import ems.service.DepartmentManager;
import ems.service.EmployeeManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main application window. A CardLayout keeps each feature in one consistent window. */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String ADD = "add";
    public static final String VIEW = "view";
    public static final String SEARCH = "search";
    public static final String DEPARTMENTS = "departments";

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final DashboardPanel dashboardPanel;
    private final AddEmployeePanel addEmployeePanel;
    private final SearchUpdatePanel searchUpdatePanel;
    private final ViewEmployeesPanel viewEmployeesPanel;
    private final DepartmentPanel departmentPanel;
    private final Runnable onLogout;
    private final Map<String, JPanel> panels = new LinkedHashMap<String, JPanel>();
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<String, JButton>();

    public MainFrame(EmployeeManager employeeManager, DepartmentManager departmentManager, Runnable onLogout) {
        this.onLogout = onLogout;
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        dashboardPanel = new DashboardPanel();
        addEmployeePanel = new AddEmployeePanel(employeeManager);
        searchUpdatePanel = new SearchUpdatePanel(employeeManager);
        viewEmployeesPanel = new ViewEmployeesPanel(employeeManager);
        departmentPanel = new DepartmentPanel(departmentManager, employeeManager);

        registerPanel(DASHBOARD, dashboardPanel);
        registerPanel(ADD, addEmployeePanel);
        registerPanel(VIEW, viewEmployeesPanel);
        registerPanel(SEARCH, searchUpdatePanel);
        registerPanel(DEPARTMENTS, departmentPanel);

        setTitle("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildNavigationBar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                showPanel(DASHBOARD);
            }
        });
    }

    private void registerPanel(String name, JPanel panel) {
        panels.put(name, panel);
        contentPanel.add(panel, name);
    }

    private JPanel buildNavigationBar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 20));
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 12, 20, 12));
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel brand = new JLabel("EMS");
        brand.setFont(Theme.font(java.awt.Font.BOLD, 22f));
        brand.setForeground(Theme.SURFACE);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));
        menu.setOpaque(false);
        addNavigationButton(menu, DASHBOARD, "Dashboard");
        addNavigationButton(menu, ADD, "Add Employee");
        addNavigationButton(menu, VIEW, "View Employees");
        addNavigationButton(menu, SEARCH, "Search / Update");
        addNavigationButton(menu, DEPARTMENTS, "Departments");
        sidebar.add(menu, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        Theme.styleButton(logoutButton, "secondary");
        logoutButton.addActionListener(event -> handleLogout());
        sidebar.add(logoutButton, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavigationButton(JPanel menu, String panelName, String text) {
        JButton button = new JButton(text);
        Theme.styleSidebarButton(button, false);
        button.addActionListener(event -> showPanel(panelName));
        navigationButtons.put(panelName, button);
        menu.add(button);
    }

    public void showPanel(String name) {
        JPanel panel = panels.get(name);
        if (panel == null) {
            return;
        }
        cardLayout.show(contentPanel, name);
        if (panel instanceof Refreshable) {
            ((Refreshable) panel).refresh();
        }
        for (Map.Entry<String, JButton> entry : navigationButtons.entrySet()) {
            Theme.styleSidebarButton(entry.getValue(), entry.getKey().equals(name));
        }
    }

    private void handleLogout() {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            dispose();
            if (onLogout != null) {
                onLogout.run();
            }
        }
    }
}
