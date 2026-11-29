package ems.service;

/** TODO P1: validation exception contract. */
public class ValidationException extends RuntimeException {
    private final String fieldName;
    public ValidationException(String fieldName, String message) { super(message); this.fieldName = fieldName; }
    public String getFieldName() { return fieldName; }
}
