package ems.service;

import ems.model.Department;
import ems.storage.DataStorageException;
import ems.storage.FileHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Owns the department list. Every change is saved at once; if the save fails the change is undone and the
 * exception is rethrown (contract decision 5).
 *
 * deleteDepartment does NOT check for employees. The GUI must call EmployeeManager.removeDepartment instead
 * (contract decision 10).
 */
public class DepartmentManager {

    private List<Department> departments;
    private final FileHandler fileHandler;

    public DepartmentManager(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
        this.departments = new ArrayList<>();
    }

    /** Loads departments from the file. An empty result (first launch) seeds the five default departments. */
    public void loadData() {
        departments = new ArrayList<>(fileHandler.loadDepartments());
        if (departments.isEmpty()) {
            seedDefaultDepartments();
        }
    }

    /** Note: the name of the given object is trimmed (side effect on the caller's object). */
    public void addDepartment(Department department) {
        if (department == null) {
            throw new ValidationException(Validator.FIELD_DEPT_NAME, "Department is required");
        }
        Validator.requirePositive(department.getId(), Validator.FIELD_DEPT_ID);
        Validator.requireNonBlank(department.getName(), Validator.FIELD_DEPT_NAME);
        if (isIdTaken(department.getId())) {
            throw new ValidationException(Validator.FIELD_DEPT_ID,
                    "Department ID " + department.getId() + " is already used");
        }
        String name = department.getName().trim();
        if (isNameTaken(name)) {
            throw new ValidationException(Validator.FIELD_DEPT_NAME,
                    "Department name \"" + name + "\" already exists");
        }
        department.setName(name);
        departments.add(department);
        try {
            saveDepartments();
        } catch (DataStorageException e) {
            departments.remove(department);
            throw e;
        }
    }

    public void renameDepartment(int id, String newName) {
        Department department = findById(id);
        if (department == null) {
            throw new ValidationException(Validator.FIELD_DEPT_ID, "Department not found");
        }
        Validator.requireNonBlank(newName, Validator.FIELD_DEPT_NAME);
        String name = newName.trim();
        for (Department other : departments) {
            if (other.getId() != id && other.getName().equalsIgnoreCase(name)) {
                throw new ValidationException(Validator.FIELD_DEPT_NAME,
                        "Department name \"" + name + "\" already exists");
            }
        }
        String oldName = department.getName();
        department.setName(name);
        try {
            saveDepartments();
        } catch (DataStorageException e) {
            department.setName(oldName);
            throw e;
        }
    }

    public void deleteDepartment(int id) {
        int index = indexOf(id);
        if (index < 0) {
            throw new ValidationException(Validator.FIELD_DEPT_ID, "Department not found");
        }
        Department removed = departments.remove(index);
        try {
            saveDepartments();
        } catch (DataStorageException e) {
            departments.add(index, removed);
            throw e;
        }
    }

    /** A copy: changing the returned list does not change the manager. */
    public List<Department> getAllDepartments() {
        return new ArrayList<>(departments);
    }

    /** The department or null. */
    public Department findById(int id) {
        int index = indexOf(id);
        return index < 0 ? null : departments.get(index);
    }

    /** Case-insensitive. The department or null. */
    public Department findByName(String name) {
        if (name == null) {
            return null;
        }
        String wanted = name.trim();
        for (Department d : departments) {
            if (d.getName().equalsIgnoreCase(wanted)) {
                return d;
            }
        }
        return null;
    }

    public boolean isIdTaken(int id) {
        return indexOf(id) >= 0;
    }

    /** Case-insensitive. */
    public boolean isNameTaken(String name) {
        return findByName(name) != null;
    }

    private int indexOf(int id) {
        for (int i = 0; i < departments.size(); i++) {
            if (departments.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private void seedDefaultDepartments() {
        departments.add(new Department(1, "IT"));
        departments.add(new Department(2, "Human Resources"));
        departments.add(new Department(3, "Finance"));
        departments.add(new Department(4, "Marketing"));
        departments.add(new Department(5, "Sales"));
        try {
            saveDepartments();
        } catch (DataStorageException e) {
            departments.clear();
            throw e;
        }
    }

    private void saveDepartments() {
        fileHandler.saveDepartments(departments);
    }
}
