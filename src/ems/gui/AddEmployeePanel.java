package ems.gui;

import ems.model.Employee;
import ems.service.EmployeeManager;
import ems.service.ValidationException;
import ems.storage.DataStorageException;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Screen for creating a new employee. */
public class AddEmployeePanel extends JPanel implements Refreshable {
    private final EmployeeManager employeeManager;
    private final EmployeeFormPanel form;
    private JButton addButton;
    private JButton clearButton;

    public AddEmployeePanel(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
        form = new EmployeeFormPanel(true);
        initComponents();
        refresh();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(32, 32, 32, 32));
        add(Theme.createTitle("Add Employee"), BorderLayout.NORTH);

        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(0, 16));
        card.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        addButton = new JButton("Add Employee");
        clearButton = new JButton("Clear");
        Theme.styleButton(addButton);
        Theme.styleButton(clearButton, "secondary");
        addButton.addActionListener(event -> handleAdd());
        clearButton.addActionListener(event -> handleClear());
        buttons.add(addButton);
        buttons.add(clearButton);
        card.add(buttons, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    @Override
    public void refresh() { form.setDepartments(employeeManager.getDepartments()); }

    private void handleAdd() {
        try {
            Employee employee = form.buildEmployee();
            employeeManager.addEmployee(employee);
            JOptionPane.showMessageDialog(this, "Employee added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            form.clearForm();
        } catch (ValidationException exception) {
            form.highlightInvalid(exception);
            showError(exception.getMessage());
        } catch (DataStorageException exception) {
            showError(exception.getMessage());
        }
    }

    private void handleClear() { form.clearForm(); }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
