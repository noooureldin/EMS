package ems.gui;

import ems.service.AuthService;
import ems.service.DepartmentManager;
import ems.service.EmployeeManager;
import ems.storage.DataStorageException;
import ems.storage.FileHandler;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Entry point. Builds the managers once and shares them, so nothing is reloaded after a logout.
 * Departments are loaded BEFORE employees (contract decision 4).
 */
public class Main {

    private static DepartmentManager departmentManager;
    private static EmployeeManager employeeManager;
    private static AuthService authService;

    public static void main(String[] args) {
        Theme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            FileHandler fileHandler = new FileHandler("data/employees.csv", "data/departments.csv");
            departmentManager = new DepartmentManager(fileHandler);
            employeeManager = new EmployeeManager(departmentManager, fileHandler);
            authService = new AuthService();
            try {
                departmentManager.loadData();
                employeeManager.loadData();
            } catch (DataStorageException e) {
                JOptionPane.showMessageDialog(null,
                        "Could not load saved data:\n" + e.getMessage()
                                + "\nThe app will close so your files are not overwritten.",
                        "Startup error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            showLogin();
        });
    }

    private static void showLogin() {
        new LoginFrame(authService, Main::showMain).setVisible(true);
    }

    private static void showMain() {
        new MainFrame(employeeManager, departmentManager, Main::showLogin).setVisible(true);
    }
}
