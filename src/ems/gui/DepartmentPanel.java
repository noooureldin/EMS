package ems.gui;

import ems.model.Department;
import ems.service.DepartmentManager;
import ems.service.EmployeeManager;
import ems.service.ValidationException;
import ems.service.Validator;
import ems.storage.DataStorageException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Screen 6 (Departments wireframe): form card on the left, department table on the right.
 *
 * Selecting a row fills the fields and locks the ID (an ID never changes). Clicking an empty part of the
 * table clears the selection so a new department can be added.
 * Delete goes through EmployeeManager.removeDepartment (it checks for employees), never directly.
 */
public class DepartmentPanel extends JPanel implements Refreshable {

    private static final int NO_SELECTION = -1;

    private final DepartmentManager departmentManager;
    private final EmployeeManager employeeManager;

    private JTextField idField;
    private JTextField nameField;
    private JTable departmentTable;
    private DefaultTableModel tableModel;

    private int selectedId = NO_SELECTION;
    private boolean updating = false;   // true while the table is rebuilt, so the selection listener stays quiet

    public DepartmentPanel(DepartmentManager departmentManager, EmployeeManager employeeManager) {
        this.departmentManager = departmentManager;
        this.employeeManager = employeeManager;
        initComponents();
        refresh();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(32, 32, 32, 32));

        add(Theme.createTitle("Manage Departments"), BorderLayout.NORTH);

        // ---- left card ----
        idField = new JTextField();
        nameField = new JTextField();
        Theme.styleField(idField);
        Theme.styleField(nameField);
        Theme.clearInvalidOnEdit(idField);
        Theme.clearInvalidOnEdit(nameField);
        // Enter in the name field = Add (or Rename when a row is selected)
        nameField.addActionListener(e -> {
            if (selectedId == NO_SELECTION) {
                handleAdd();
            } else {
                handleRename();
            }
        });

        JButton addButton = new JButton("Add");
        JButton renameButton = new JButton("Rename");
        JButton deleteButton = new JButton("Delete");
        Theme.styleButton(addButton, "primary");
        Theme.styleButton(renameButton, "secondary");
        Theme.styleButton(deleteButton, "danger");
        addButton.addActionListener(e -> handleAdd());
        renameButton.addActionListener(e -> handleRename());
        deleteButton.addActionListener(e -> handleDelete());

        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(renameButton);
        buttons.add(deleteButton);

        JPanel hint = new JPanel(new GridLayout(2, 1, 0, 2));   // two short one-line labels: no wrapping, no clipping
        hint.setOpaque(false);
        hint.add(Theme.createHint("Delete is blocked while employees use it."));
        hint.add(Theme.createHint("Click an empty table area to add a new one."));

        JPanel card = Theme.createCard();
        card.setLayout(new GridBagLayout());
        int row = 0;
        JLabel cardTitle = new JLabel("Department details");
        cardTitle.setFont(Theme.font(java.awt.Font.BOLD, 15f));
        cardTitle.setForeground(Theme.TEXT);
        row = addRow(card, cardTitle, row, 16);
        row = addRow(card, Theme.createFieldLabel("Department ID"), row, 4);
        row = addRow(card, idField, row, 16);
        row = addRow(card, Theme.createFieldLabel("Department Name"), row, 4);
        row = addRow(card, nameField, row, 22);
        row = addRow(card, buttons, row, 14);
        addRow(card, hint, row, 0);
        card.setPreferredSize(new Dimension(340, card.getPreferredSize().height));

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(card, BorderLayout.NORTH);

        // ---- right table ----
        tableModel = new DefaultTableModel(new String[]{"ID", "Department Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        departmentTable = new JTable(tableModel);
        departmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(departmentTable);
        departmentTable.getColumnModel().getColumn(0).setMaxWidth(110);
        departmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleRowSelected();
            }
        });
        departmentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (departmentTable.rowAtPoint(e.getPoint()) < 0) {
                    clearForm();
                }
            }
        });
        JScrollPane scroll = new JScrollPane(departmentTable);
        Theme.styleScrollPane(scroll);

        JPanel center = new JPanel(new BorderLayout(20, 0));
        center.setOpaque(false);
        center.add(left, BorderLayout.WEST);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private static int addRow(JPanel panel, java.awt.Component c, int row, int bottomGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, bottomGap, 0);
        panel.add(c, gc);
        return row + 1;
    }

    // =====================================================================================
    // Refreshable
    // =====================================================================================

    /** Reloads the rows. Keeps the selection if that department still exists. */
    @Override
    public void refresh() {
        refreshTable();
    }

    private void refreshTable() {
        int keepId = selectedId;
        updating = true;
        try {
            tableModel.setRowCount(0);
            List<Department> all = departmentManager.getAllDepartments();
            int keepRow = -1;
            for (int i = 0; i < all.size(); i++) {
                Department d = all.get(i);
                tableModel.addRow(new Object[]{d.getId(), d.getName()});
                if (d.getId() == keepId) {
                    keepRow = i;
                }
            }
            if (keepRow >= 0) {
                departmentTable.setRowSelectionInterval(keepRow, keepRow);
                nameField.setText(all.get(keepRow).getName());
            } else {
                departmentTable.clearSelection();
                if (keepId != NO_SELECTION) {
                    selectedId = NO_SELECTION;
                    idField.setText("");
                    nameField.setText("");
                    setIdEditable(true);
                }
            }
        } finally {
            updating = false;
        }
    }

    // =====================================================================================
    // Handlers
    // =====================================================================================

    private void handleRowSelected() {
        if (updating) {
            return;
        }
        int viewRow = departmentTable.getSelectedRow();
        if (viewRow < 0) {
            selectedId = NO_SELECTION;
            setIdEditable(true);
            return;
        }
        int row = departmentTable.convertRowIndexToModel(viewRow);
        selectedId = (Integer) tableModel.getValueAt(row, 0);
        idField.setText(String.valueOf(selectedId));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        setIdEditable(false);
    }

    private void handleAdd() {
        if (selectedId != NO_SELECTION) {
            // a row is selected and its ID is locked: start a fresh form (focus on ID) instead of a confusing "ID already used"
            clearForm();
            idField.requestFocusInWindow();
            return;
        }
        try {
            int id = Validator.parseInt(idField.getText(), Validator.FIELD_DEPT_ID);
            departmentManager.addDepartment(new Department(id, nameField.getText()));
            refresh();
            clearForm();
            JOptionPane.showMessageDialog(this, "Department added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidationException ex) {
            showValidationError(ex, JOptionPane.ERROR_MESSAGE);
        } catch (DataStorageException ex) {
            showSaveError(ex);
        }
    }

    private void handleRename() {
        if (selectedId == NO_SELECTION) {
            showSelectFirst();
            return;
        }
        try {
            departmentManager.renameDepartment(selectedId, nameField.getText());
            refresh();
            JOptionPane.showMessageDialog(this, "Department renamed successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidationException ex) {
            showValidationError(ex, JOptionPane.ERROR_MESSAGE);
        } catch (DataStorageException ex) {
            showSaveError(ex);
        }
    }

    private void handleDelete() {
        if (selectedId == NO_SELECTION) {
            showSelectFirst();
            return;
        }
        Department department = departmentManager.findById(selectedId);
        String label = department == null ? "ID " + selectedId : "\"" + department.getName() + "\"";
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete department " + label + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;   // No: the department stays
        }
        try {
            employeeManager.removeDepartment(selectedId);   // checks for employees first (decision 10)
            refresh();
            clearForm();
            JOptionPane.showMessageDialog(this, "Department deleted successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidationException ex) {
            showValidationError(ex, JOptionPane.WARNING_MESSAGE);   // e.g. "Cannot delete ...: 3 employee(s) still belong to it"
        } catch (DataStorageException ex) {
            showSaveError(ex);
        }
    }

    // =====================================================================================
    // Helpers
    // =====================================================================================

    /** Empties the fields, removes the selection and unlocks the ID. */
    private void clearForm() {
        updating = true;
        try {
            departmentTable.clearSelection();
        } finally {
            updating = false;
        }
        selectedId = NO_SELECTION;
        idField.setText("");
        nameField.setText("");
        Theme.markValid(idField);
        Theme.markValid(nameField);
        setIdEditable(true);
    }

    private void setIdEditable(boolean editable) {
        idField.setEditable(editable);
        idField.setBackground(editable ? Theme.SURFACE : Theme.BACKGROUND);
    }

    private void showValidationError(ValidationException ex, int messageType) {
        JTextField target = null;
        if (Validator.FIELD_DEPT_ID.equals(ex.getFieldName()) && idField.isEditable()) {
            target = idField;
        } else if (Validator.FIELD_DEPT_NAME.equals(ex.getFieldName())) {
            target = nameField;
        }
        if (target != null) {
            Theme.markInvalid(target);
        }
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                messageType == JOptionPane.WARNING_MESSAGE ? "Warning" : "Error", messageType);
        if (target != null) {
            target.requestFocusInWindow();
        }
    }

    private void showSaveError(DataStorageException ex) {
        JOptionPane.showMessageDialog(this, "Could not save data: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSelectFirst() {
        JOptionPane.showMessageDialog(this, "Please select a department first",
                "Departments", JOptionPane.WARNING_MESSAGE);
    }
}
