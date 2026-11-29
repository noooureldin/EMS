package ems.gui;

import ems.model.Department;
import ems.model.Employee;
import ems.model.EmployeeType;
import ems.model.FullTimeEmployee;
import ems.model.PartTimeEmployee;
import ems.service.ValidationException;
import ems.service.Validator;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Shared employee editor used by Add Employee and Search / Update. */
public class EmployeeFormPanel extends JPanel {
    private final boolean autoGenerateIdWhenBlank;
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField ageField = new JTextField();
    private final JTextField positionField = new JTextField();
    private final JComboBox<Department> departmentCombo = new JComboBox<Department>();
    private final JComboBox<String> typeCombo = new JComboBox<String>(new String[]{"Full-Time", "Part-Time"});
    private final JTextField basicSalaryField = new JTextField();
    private final JTextField bonusField = new JTextField();
    private final JTextField hourlyRateField = new JTextField();
    private final JTextField hoursWorkedField = new JTextField();
    private final Map<String, JLabel> errorLabels = new HashMap<String, JLabel>();
    private final Map<String, JTextField> textFields = new HashMap<String, JTextField>();
    private final Map<String, Component> labels = new HashMap<String, Component>();

    public EmployeeFormPanel() {
        this(false);
    }

    EmployeeFormPanel(boolean autoGenerateIdWhenBlank) {
        this.autoGenerateIdWhenBlank = autoGenerateIdWhenBlank;
        initComponents();
    }

    private void initComponents() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        styleTextField(Validator.FIELD_ID, idField);
        styleTextField(Validator.FIELD_NAME, nameField);
        styleTextField(Validator.FIELD_AGE, ageField);
        styleTextField(Validator.FIELD_POSITION, positionField);
        styleTextField(Validator.FIELD_BASIC, basicSalaryField);
        styleTextField(Validator.FIELD_BONUS, bonusField);
        styleTextField(Validator.FIELD_RATE, hourlyRateField);
        styleTextField(Validator.FIELD_HOURS, hoursWorkedField);
        Theme.styleCombo(departmentCombo);
        Theme.styleCombo(typeCombo);

        addField(0, Validator.FIELD_ID,
                autoGenerateIdWhenBlank ? "Employee ID (auto if blank)" : "Employee ID", idField);
        if (autoGenerateIdWhenBlank) idField.setToolTipText("Leave blank to generate a unique ID");
        addField(1, Validator.FIELD_NAME, "Full name", nameField);
        addField(2, Validator.FIELD_AGE, "Age", ageField);
        addField(3, Validator.FIELD_POSITION, "Position", positionField);
        addCombo(4, Validator.FIELD_DEPARTMENT, "Department", departmentCombo);
        addCombo(5, Validator.FIELD_TYPE, "Employee type", typeCombo);
        addField(6, Validator.FIELD_BASIC, "Basic salary (EGP)", basicSalaryField);
        addField(7, Validator.FIELD_BONUS, "Bonus (EGP)", bonusField);
        addField(8, Validator.FIELD_RATE, "Hourly rate (EGP)", hourlyRateField);
        addField(9, Validator.FIELD_HOURS, "Hours worked", hoursWorkedField);
        typeCombo.addActionListener(event -> onTypeChanged());
        onTypeChanged();
    }

    private void styleTextField(String fieldName, JTextField field) {
        Theme.styleField(field);
        Theme.clearInvalidOnEdit(field);
        textFields.put(fieldName, field);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                validateField(fieldName);
            }
        });
    }

    private void addField(int row, String fieldName, String labelText, JTextField field) {
        JLabel label = Theme.createFieldLabel(labelText);
        JLabel error = createErrorLabel();
        labels.put(fieldName, label);
        errorLabels.put(fieldName, error);
        addAt(label, 0, row * 2, 0.0);
        addAt(field, 1, row * 2, 1.0);
        addAt(error, 1, row * 2 + 1, 1.0);
    }

    private void addCombo(int row, String fieldName, String labelText, JComboBox<?> combo) {
        JLabel label = Theme.createFieldLabel(labelText);
        JLabel error = createErrorLabel();
        labels.put(fieldName, label);
        errorLabels.put(fieldName, error);
        addAt(label, 0, row * 2, 0.0);
        addAt(combo, 1, row * 2, 1.0);
        addAt(error, 1, row * 2 + 1, 1.0);
    }

    private void addAt(Component component, int column, int row, double weightX) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.weightx = weightX;
        constraints.fill = column == 1 ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(2, column == 0 ? 0 : 12, 2, 0);
        add(component, constraints);
    }

    private JLabel createErrorLabel() {
        JLabel label = Theme.createHint(" ");
        label.setForeground(Theme.ERROR);
        return label;
    }

    private void onTypeChanged() {
        boolean partTime = isPartTime();
        setFieldVisible(Validator.FIELD_BASIC, !partTime);
        setFieldVisible(Validator.FIELD_BONUS, !partTime);
        setFieldVisible(Validator.FIELD_RATE, partTime);
        setFieldVisible(Validator.FIELD_HOURS, partTime);
        revalidate();
        repaint();
    }

    private void setFieldVisible(String fieldName, boolean visible) {
        Component label = labels.get(fieldName);
        JTextField field = textFields.get(fieldName);
        JLabel error = errorLabels.get(fieldName);
        if (label != null) label.setVisible(visible);
        if (field != null) field.setVisible(visible);
        if (error != null) error.setVisible(visible);
    }

    private boolean validateField(String fieldName) {
        if ((Validator.FIELD_BASIC.equals(fieldName) || Validator.FIELD_BONUS.equals(fieldName)) && isPartTime()) return true;
        if ((Validator.FIELD_RATE.equals(fieldName) || Validator.FIELD_HOURS.equals(fieldName)) && !isPartTime()) return true;
        if (Validator.FIELD_ID.equals(fieldName) && autoGenerateIdWhenBlank && idField.getText().trim().isEmpty()) {
            Theme.markValid(idField);
            showFieldError(fieldName, " ");
            return true;
        }
        try {
            if (Validator.FIELD_ID.equals(fieldName)) Validator.requirePositive(Validator.parseInt(idField.getText(), fieldName), fieldName);
            else if (Validator.FIELD_NAME.equals(fieldName)) Validator.requireWords(nameField.getText(), fieldName);
            else if (Validator.FIELD_AGE.equals(fieldName)) Validator.requirePositive(Validator.parseInt(ageField.getText(), fieldName), fieldName);
            else if (Validator.FIELD_POSITION.equals(fieldName)) Validator.requireWords(positionField.getText(), fieldName);
            else if (Validator.FIELD_BASIC.equals(fieldName)) Validator.parseNonNegativeDouble(basicSalaryField.getText(), fieldName);
            else if (Validator.FIELD_BONUS.equals(fieldName)) Validator.parseNonNegativeDouble(bonusField.getText(), fieldName);
            else if (Validator.FIELD_RATE.equals(fieldName)) Validator.parseNonNegativeDouble(hourlyRateField.getText(), fieldName);
            else if (Validator.FIELD_HOURS.equals(fieldName)) Validator.parseNonNegativeDouble(hoursWorkedField.getText(), fieldName);
            Theme.markValid(textFields.get(fieldName));
            showFieldError(fieldName, " ");
            return true;
        } catch (ValidationException exception) {
            highlightInvalid(exception);
            return false;
        }
    }

    private void showFieldError(String fieldName, String message) {
        JLabel label = errorLabels.get(fieldName);
        if (label != null) label.setText(message == null || message.isEmpty() ? " " : message);
    }

    private void clearErrors() {
        for (Map.Entry<String, JLabel> entry : errorLabels.entrySet()) {
            entry.getValue().setText(" ");
        }
        for (JTextField field : textFields.values()) Theme.markValid(field);
    }

    public void highlightInvalid(ValidationException exception) {
        if (exception == null) return;
        JTextField field = textFields.get(exception.getFieldName());
        if (field != null) Theme.markInvalid(field);
        showFieldError(exception.getFieldName(), exception.getMessage());
    }

    public void setDepartments(List<Department> departments) {
        Department selected = (Department) departmentCombo.getSelectedItem();
        departmentCombo.removeAllItems();
        for (Department department : departments) departmentCombo.addItem(department);
        if (selected != null) {
            for (int index = 0; index < departmentCombo.getItemCount(); index++) {
                if (departmentCombo.getItemAt(index).getId() == selected.getId()) {
                    departmentCombo.setSelectedIndex(index);
                    return;
                }
            }
        }
    }

    public Employee buildEmployee() {
        clearErrors();
        String enteredId = idField.getText().trim();
        int id;
        if (autoGenerateIdWhenBlank && enteredId.isEmpty()) {
            id = 0;
        } else {
            id = Validator.parseInt(enteredId, Validator.FIELD_ID);
            Validator.requirePositive(id, Validator.FIELD_ID);
        }
        Validator.requireWords(nameField.getText(), Validator.FIELD_NAME);
        int age = Validator.parseInt(ageField.getText(), Validator.FIELD_AGE);
        Validator.requirePositive(age, Validator.FIELD_AGE);
        Validator.requireWords(positionField.getText(), Validator.FIELD_POSITION);
        Department department = (Department) departmentCombo.getSelectedItem();
        if (department == null) throw new ValidationException(Validator.FIELD_DEPARTMENT, "Department is required");
        if (isPartTime()) {
            double rate = Validator.parseNonNegativeDouble(hourlyRateField.getText(), Validator.FIELD_RATE);
            double hours = Validator.parseNonNegativeDouble(hoursWorkedField.getText(), Validator.FIELD_HOURS);
            return new PartTimeEmployee(id, nameField.getText().trim(), age, department, positionField.getText().trim(), rate, hours);
        }
        double basic = Validator.parseNonNegativeDouble(basicSalaryField.getText(), Validator.FIELD_BASIC);
        double bonus = Validator.parseNonNegativeDouble(bonusField.getText(), Validator.FIELD_BONUS);
        return new FullTimeEmployee(id, nameField.getText().trim(), age, department, positionField.getText().trim(), basic, bonus);
    }

    public void loadEmployee(Employee employee) {
        clearErrors();
        idField.setText(String.valueOf(employee.getId()));
        nameField.setText(employee.getFullName());
        ageField.setText(String.valueOf(employee.getAge()));
        positionField.setText(employee.getPosition());
        typeCombo.setSelectedItem(employee.getType().getLabel());
        if (employee instanceof FullTimeEmployee) {
            FullTimeEmployee fullTime = (FullTimeEmployee) employee;
            basicSalaryField.setText(String.valueOf(fullTime.getBasicSalary()));
            bonusField.setText(String.valueOf(fullTime.getBonus()));
        } else if (employee instanceof PartTimeEmployee) {
            PartTimeEmployee partTime = (PartTimeEmployee) employee;
            hourlyRateField.setText(String.valueOf(partTime.getHourlyRate()));
            hoursWorkedField.setText(String.valueOf(partTime.getHoursWorked()));
        }
        departmentCombo.setSelectedItem(employee.getDepartment());
        onTypeChanged();
    }

    public void clearForm() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        positionField.setText("");
        basicSalaryField.setText("");
        bonusField.setText("");
        hourlyRateField.setText("");
        hoursWorkedField.setText("");
        typeCombo.setSelectedIndex(0);
        if (departmentCombo.getItemCount() > 0) departmentCombo.setSelectedIndex(0);
        clearErrors();
        onTypeChanged();
    }

    private boolean isPartTime() { return "Part-Time".equals(typeCombo.getSelectedItem()); }
}
