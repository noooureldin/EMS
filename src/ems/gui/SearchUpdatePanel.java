package ems.gui;

import ems.model.Employee;
import ems.service.EmployeeManager;
import ems.service.ValidationException;
import ems.service.Validator;
import ems.storage.DataStorageException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Searches employees and updates the employee selected in the result table. */
public class SearchUpdatePanel extends JPanel implements Refreshable {

    private final EmployeeManager employeeManager;
    private final EmployeeFormPanel form;
    private JComboBox<String> searchByCombo;
    private JTextField searchField;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private int selectedEmployeeId = -1;
    private String lastSearchType = "ID";
    private String lastSearchText = "";

    public SearchUpdatePanel(EmployeeManager employeeManager) {
        this.employeeManager = employeeManager;
        form = new EmployeeFormPanel();
        initComponents();
        refresh();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(32, 32, 32, 32));
        add(Theme.createTitle("Search / Update Employee"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(buildSearchArea(), BorderLayout.NORTH);

        JPanel resultsArea = buildResultsArea();
        resultsArea.setMinimumSize(new Dimension(0, 120));
        Dimension resultsSize = resultsArea.getPreferredSize();
        resultsArea.setPreferredSize(new Dimension(resultsSize.width, 180));

        JScrollPane editScrollPane = new JScrollPane(buildEditArea(),
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        editScrollPane.setBorder(null);
        editScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, resultsArea, editScrollPane);
        splitPane.setResizeWeight(0.35);
        splitPane.setContinuousLayout(true);
        splitPane.setDividerLocation(180);
        body.add(splitPane, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildSearchArea() {
        JPanel card = Theme.createCard();
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        card.add(Theme.createFieldLabel("Search by"));
        searchByCombo = new JComboBox<String>(new String[]{"ID", "Name", "Department"});
        Theme.styleCombo(searchByCombo);
        card.add(searchByCombo);
        searchField = new JTextField(22);
        Theme.styleField(searchField);
        searchField.addActionListener(event -> handleSearch());
        card.add(searchField);
        JButton searchButton = new JButton("Search");
        Theme.styleButton(searchButton);
        searchButton.addActionListener(event -> handleSearch());
        card.add(searchButton);
        return card;
    }

    private JPanel buildResultsArea() {
        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.createFieldLabel("Search results"), BorderLayout.NORTH);
        tableModel = new DefaultTableModel(new Object[]{"ID", "Full name", "Age", "Department", "Position", "Type", "Salary (EGP)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(tableModel);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.getSelectionModel().addListSelectionListener(this::handleRowSelected);
        Theme.styleTable(resultsTable);
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        Theme.styleScrollPane(scrollPane);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEditArea() {
        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(0, 12));
        card.add(Theme.createFieldLabel("Edit selected employee"), BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton updateButton = new JButton("Update Employee");
        Theme.styleButton(updateButton);
        updateButton.addActionListener(event -> handleUpdate());
        JButton clearButton = new JButton("Clear");
        Theme.styleButton(clearButton, "secondary");
        clearButton.addActionListener(event -> {
            resultsTable.clearSelection();
            selectedEmployeeId = -1;
            form.clearForm();
        });
        buttons.add(updateButton);
        buttons.add(clearButton);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private void handleSearch() {
        String text = searchField.getText();
        if (text == null || text.trim().isEmpty()) {
            showError("Please enter a search value");
            return;
        }
        try {
            String type = (String) searchByCombo.getSelectedItem();
            List<Employee> employees;
            if ("ID".equals(type)) {
                Employee employee = employeeManager.searchById(Validator.parseInt(text, Validator.FIELD_ID));
                employees = new ArrayList<Employee>();
                if (employee != null) {
                    employees.add(employee);
                }
            } else if ("Name".equals(type)) {
                employees = employeeManager.searchByName(text);
            } else {
                employees = employeeManager.filterByDepartment(text);
            }
            lastSearchType = type;
            lastSearchText = text;
            showResults(employees);
        } catch (ValidationException exception) {
            showError(exception.getMessage());
        }
    }

    private void showResults(List<Employee> employees) {
        tableModel.setRowCount(0);
        for (Employee employee : employees) {
            tableModel.addRow(toRow(employee));
        }
        selectedEmployeeId = -1;
        form.clearForm();
        if (employees.isEmpty()) {
            showError("No matching employees found");
        }
    }

    private void handleRowSelected(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int row = resultsTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        Employee employee = employeeManager.searchById(id);
        if (employee != null) {
            selectedEmployeeId = id;
            form.loadEmployee(employee);
        }
    }

    private void handleUpdate() {
        if (selectedEmployeeId == -1) {
            showError("Please select an employee first");
            return;
        }
        try {
            Employee updated = form.buildEmployee();
            employeeManager.updateEmployee(selectedEmployeeId, updated);
            JOptionPane.showMessageDialog(this, "Employee updated successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            rerunLastSearch();
            form.clearForm();
            selectedEmployeeId = -1;
        } catch (ValidationException exception) {
            form.highlightInvalid(exception);
            showError(exception.getMessage());
        } catch (DataStorageException exception) {
            showError(exception.getMessage());
        }
    }

    private void rerunLastSearch() {
        searchByCombo.setSelectedItem(lastSearchType);
        searchField.setText(lastSearchText);
        handleSearch();
    }

    @Override
    public void refresh() {
        form.setDepartments(employeeManager.getDepartments());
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
