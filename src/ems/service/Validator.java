package ems.service;

import ems.model.Employee;
import ems.model.FullTimeEmployee;
import ems.model.PartTimeEmployee;

/** Shared validation rules for the GUI and service layers. */
public final class Validator {
    public static final String FIELD_ID = "Employee ID";
    public static final String FIELD_NAME = "Full name";
    public static final String FIELD_AGE = "Age";
    public static final String FIELD_POSITION = "Position";
    public static final String FIELD_DEPARTMENT = "Department";
    public static final String FIELD_TYPE = "Employee type";
    public static final String FIELD_BASIC = "Basic salary";
    public static final String FIELD_BONUS = "Bonus";
    public static final String FIELD_RATE = "Hourly rate";
    public static final String FIELD_HOURS = "Hours worked";
    public static final String FIELD_DEPT_ID = "Department ID";
    public static final String FIELD_DEPT_NAME = "Department name";

    private Validator() { }

    public static int parseInt(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            throw new ValidationException(fieldName, fieldName + " must be a whole number");
        }
    }

    public static double parseNonNegativeDouble(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required");
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) throw new NumberFormatException();
            requireNonNegative(value, fieldName);
            return value;
        } catch (NumberFormatException exception) {
            throw new ValidationException(fieldName, fieldName + " must be a number");
        }
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " is required");
        }
        if (value.indexOf(',') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new ValidationException(fieldName, fieldName + " must not contain commas or line breaks");
        }
    }

    public static void requireWords(String value, String fieldName) {
        requireNonBlank(value, fieldName);
        boolean containsLetter = false;
        for (int index = 0; index < value.length();) {
            int codePoint = value.codePointAt(index);
            if (Character.isDigit(codePoint)) {
                throw new ValidationException(fieldName, fieldName + " must contain words, not numbers");
            }
            if (Character.isLetter(codePoint)) {
                containsLetter = true;
            }
            index += Character.charCount(codePoint);
        }
        if (!containsLetter) {
            throw new ValidationException(fieldName, fieldName + " must contain words");
        }
    }

    public static void requirePositive(int value, String fieldName) {
        if (value <= 0) throw new ValidationException(fieldName, fieldName + " must be greater than 0");
    }

    public static void requireNonNegative(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new ValidationException(fieldName, fieldName + " must be 0 or more");
        }
    }

    public static void validateEmployee(Employee employee) {
        if (employee == null) throw new ValidationException(FIELD_ID, "Employee is required");
        requirePositive(employee.getId(), FIELD_ID);
        requireWords(employee.getFullName(), FIELD_NAME);
        requirePositive(employee.getAge(), FIELD_AGE);
        requireWords(employee.getPosition(), FIELD_POSITION);
        if (employee.getDepartment() == null) {
            throw new ValidationException(FIELD_DEPARTMENT, "Selected department does not exist");
        }
        if (employee instanceof FullTimeEmployee) {
            FullTimeEmployee fullTime = (FullTimeEmployee) employee;
            requireNonNegative(fullTime.getBasicSalary(), FIELD_BASIC);
            requireNonNegative(fullTime.getBonus(), FIELD_BONUS);
        } else if (employee instanceof PartTimeEmployee) {
            PartTimeEmployee partTime = (PartTimeEmployee) employee;
            requireNonNegative(partTime.getHourlyRate(), FIELD_RATE);
            requireNonNegative(partTime.getHoursWorked(), FIELD_HOURS);
        }
    }
}
