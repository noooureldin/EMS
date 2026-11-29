package ems.service;

import ems.model.Department;
import ems.model.Employee;
import ems.storage.DataStorageException;
import ems.storage.FileHandler;
import java.util.ArrayList;
import java.util.List;

/** Owns employee operations, persistence and rollback on save failure. */
public class EmployeeManager {
    private List<Employee> employees;
    private final DepartmentManager departmentManager;
    private final FileHandler fileHandler;

    public EmployeeManager(DepartmentManager departmentManager, FileHandler fileHandler) {
        this.departmentManager = departmentManager;
        this.fileHandler = fileHandler;
        employees = new ArrayList<Employee>();
    }

    public void loadData() { employees = fileHandler.loadEmployees(departmentManager.getAllDepartments()); }

    public void addEmployee(Employee employee) {
        // ID 0 is reserved as the Add form's signal for a blank ID.
        if (employee != null && employee.getId() == 0) {
            employee.setId(generateNextEmployeeId());
        }
        Validator.validateEmployee(employee);
        checkUniqueId(employee.getId(), -1);
        checkDepartmentExists(employee.getDepartment());
        employees.add(employee);
        try {
            saveEmployees();
        } catch (DataStorageException exception) {
            employees.remove(employee);
            throw exception;
        }
    }

    public void updateEmployee(int originalId, Employee updated) {
        int index = indexOf(originalId);
        if (index < 0) throw new ValidationException(Validator.FIELD_ID, "Employee not found");
        Validator.validateEmployee(updated);
        checkUniqueId(updated.getId(), originalId);
        checkDepartmentExists(updated.getDepartment());
        Employee previous = employees.set(index, updated);
        try {
            saveEmployees();
        } catch (DataStorageException exception) {
            employees.set(index, previous);
            throw exception;
        }
    }

    public void deleteEmployee(int id) {
        int index = indexOf(id);
        if (index < 0) throw new ValidationException(Validator.FIELD_ID, "Employee not found");
        Employee removed = employees.remove(index);
        try {
            saveEmployees();
        } catch (DataStorageException exception) {
            employees.add(index, removed);
            throw exception;
        }
    }

    public List<Employee> getAllEmployees() { return new ArrayList<Employee>(employees); }

    public Employee searchById(int id) {
        int index = indexOf(id);
        return index < 0 ? null : employees.get(index);
    }

    public List<Employee> searchByName(String name) {
        List<Employee> results = new ArrayList<Employee>();
        String query = name == null ? "" : name.trim().toLowerCase();
        for (Employee employee : employees) {
            if (employee.getFullName().toLowerCase().contains(query)) results.add(employee);
        }
        return results;
    }

    public List<Employee> filterByDepartment(String name) {
        List<Employee> results = new ArrayList<Employee>();
        for (Employee employee : employees) {
            if (name != null && employee.getDepartment().getName().equalsIgnoreCase(name.trim())) results.add(employee);
        }
        return results;
    }

    public List<Department> getDepartments() { return departmentManager.getAllDepartments(); }

    public void removeDepartment(int departmentId) {
        Department department = departmentManager.findById(departmentId);
        if (department == null) throw new ValidationException(Validator.FIELD_DEPT_ID, "Department not found");
        int count = 0;
        for (Employee employee : employees) if (employee.getDepartment().getId() == departmentId) count++;
        if (count > 0) {
            throw new ValidationException(Validator.FIELD_DEPARTMENT,
                    "Cannot delete \"" + department.getName() + "\": " + count + " employee(s) still belong to it");
        }
        departmentManager.deleteDepartment(departmentId);
    }

    public boolean isIdTaken(int id) { return indexOf(id) >= 0; }

    private void checkUniqueId(int id, int ignoreId) {
        for (Employee employee : employees) {
            if (employee.getId() == id && employee.getId() != ignoreId) {
                throw new ValidationException(Validator.FIELD_ID, "Employee ID " + id + " is already used");
            }
        }
    }

    private void checkDepartmentExists(Department department) {
        if (department == null || departmentManager.findById(department.getId()) == null) {
            throw new ValidationException(Validator.FIELD_DEPARTMENT, "Selected department does not exist");
        }
    }

    private int indexOf(int id) {
        for (int index = 0; index < employees.size(); index++) if (employees.get(index).getId() == id) return index;
        return -1;
    }

    private int generateNextEmployeeId() {
        int id = 1;
        while (indexOf(id) >= 0) {
            if (id == Integer.MAX_VALUE) {
                throw new ValidationException(Validator.FIELD_ID, "No available employee IDs");
            }
            id++;
        }
        return id;
    }

    private void saveEmployees() { fileHandler.saveEmployees(employees); }
}
