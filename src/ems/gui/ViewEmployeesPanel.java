package ems.gui;

import ems.model.Employee;
import ems.service.EmployeeManager;
import ems.service.ValidationException;
import ems.storage.DataStorageException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;

/** Displays all employees, with department filtering and safe deletion. */
public class ViewEmployeesPanel extends JPanel implements Refreshable {

    private static final String ALL_DEPARTMENTS = "All Departments";
    private final EmployeeManager employeeManager;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> departmentFilterCombo;
    private JLabel totalLabel;
    private boolean refreshingFilter;

    public ViewEmployeesPanel(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
        initComponents();
        refresh();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(32, 32, 32, 32));
        add(Theme.createTitle("View Employees"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        controls.add(Theme.createFieldLabel("Filter by department"));
        departmentFilterCombo = new JComboBox<String>();
        Theme.styleCombo(departmentFilterCombo);
        departmentFilterCombo.addActionListener(event -> handleFilter());
        controls.add(departmentFilterCombo);
        JButton deleteButton = new JButton("Delete Selected");
        Theme.styleButton(deleteButton, "danger");
        deleteButton.addActionListener(event -> handleDelete());
        controls.add(deleteButton);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Full name", "Age", "Department", "Position", "Type", "Salary (EGP)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(employeeTable);
        JScrollPane tablePane = new JScrollPane(employeeTable);
        Theme.styleScrollPane(tablePane);

        totalLabel = Theme.createHint("Total: 0 employees");
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(controls, BorderLayout.NORTH);
        center.add(tablePane, BorderLayout.CENTER);
        center.add(totalLabel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        String selected = departmentFilterCombo.getSelectedItem() instanceof String
                ? (String) departmentFilterCombo.getSelectedItem() : ALL_DEPARTMENTS;
        refreshingFilter = true;
        departmentFilterCombo.removeAllItems();
        departmentFilterCombo.addItem(ALL_DEPARTMENTS);
        for (ems.model.Department department : employeeManager.getDepartments()) {
            departmentFilterCombo.addItem(department.getName());
        }
        departmentFilterCombo.setSelectedItem(selected);
        if (departmentFilterCombo.getSelectedIndex() < 0) {
            departmentFilterCombo.setSelectedItem(ALL_DEPARTMENTS);
        }
        refreshingFilter = false;
        refreshTable();
    }

    public void refreshTable() {
        String selected = (String) departmentFilterCombo.getSelectedItem();
        List<Employee> employees = ALL_DEPARTMENTS.equals(selected)
                ? employeeManager.getAllEmployees() : employeeManager.filterByDepartment(selected);
        tableModel.setRowCount(0);
        for (Employee employee : employees) {
            tableModel.addRow(toRow(employee));
        }
        totalLabel.setText("Total: " + employees.size() + (employees.size() == 1 ? " employee" : " employees"));
    }

    private void handleFilter() {
        if (!refreshingFilter) {
            refreshTable();
        }
    }

    private void handleDelete() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            showError("Please select an employee first");
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        String name = String.valueOf(tableModel.getValueAt(row, 1));
        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete employee " + id + " (" + name + ")?", "Confirm Deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            employeeManager.deleteEmployee(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Employee deleted successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        } catch (DataStorageException exception) {
            showError(exception.getMessage());
        }
    }

    private static Object[] toRow(Employee employee) {
        return new Object[]{employee.getId(), employee.getFullName(), employee.getAge(),
                employee.getDepartment().getName(), employee.getPosition(), employee.getType().getLabel(),
                String.format(Locale.US, "%,.2f", employee.calculateSalary())};
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
