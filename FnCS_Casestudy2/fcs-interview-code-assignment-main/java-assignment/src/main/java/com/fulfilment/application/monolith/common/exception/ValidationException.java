package com.fulfilment.application.monolith.common.exception;

import java.util.ArrayList;
import java.util.List;

/**
 * Exception thrown when validation of business entities or operations fails.
 * 
 * <p>
 * This exception is used to communicate validation errors with detailed
 * field-level information.
 * It supports multiple validation errors to provide comprehensive feedback to
 * clients.
 * </p>
 * 
 * <p>
 * <b>Use Cases:</b>
 * </p>
 * <ul>
 * <li>Invalid input parameters</li>
 * <li>Constraint violations</li>
 * <li>Data format errors</li>
 * <li>Required field missing</li>
 * </ul>
 * 
 * <p>
 * <b>Example Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * if (warehouse.getCapacity() <= 0) {
 *     throw new ValidationException("Capacity must be positive", "INVALID_CAPACITY");
 * }
 * }</pre>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
public class ValidationException extends WarehouseException {

    private static final long serialVersionUID = 1L;

    /**
     * List of field-specific validation errors.
     */
    private final List<FieldError> fieldErrors;

    /**
     * Constructs a new validation exception with the specified detail message.
     *
     * @param message the detail message explaining the validation failure
     */
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR");
        this.fieldErrors = new ArrayList<>();
    }

    /**
     * Constructs a new validation exception with the specified detail message and
     * error code.
     *
     * @param message   the detail message explaining the validation failure
     * @param errorCode the specific validation error code
     */
    public ValidationException(String message, String errorCode) {
        super(message, errorCode);
        this.fieldErrors = new ArrayList<>();
    }

    /**
     * Constructs a new validation exception with field-specific errors.
     *
     * @param message     the detail message explaining the validation failure
     * @param fieldErrors list of field-specific validation errors
     */
    public ValidationException(String message, List<FieldError> fieldErrors) {
        super(message, "VALIDATION_ERROR");
        this.fieldErrors = fieldErrors != null ? new ArrayList<>(fieldErrors) : new ArrayList<>();
    }

    /**
     * Adds a field-specific validation error.
     *
     * @param field the name of the field that failed validation
     * @param error the error message for this field
     * @return this exception instance for method chaining
     */
    public ValidationException addFieldError(String field, String error) {
        this.fieldErrors.add(new FieldError(field, error));
        return this;
    }

    /**
     * Gets the list of field-specific validation errors.
     *
     * @return unmodifiable list of field errors
     */
    public List<FieldError> getFieldErrors() {
        return new ArrayList<>(fieldErrors);
    }

    /**
     * Checks if this exception has field-specific errors.
     *
     * @return true if field errors exist, false otherwise
     */
    public boolean hasFieldErrors() {
        return !fieldErrors.isEmpty();
    }

    /**
     * Represents a validation error for a specific field.
     */
    public static class FieldError {
        private final String field;
        private final String message;

        /**
         * Constructs a new field error.
         *
         * @param field   the field name
         * @param message the error message
         */
        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        /**
         * Gets the field name.
         *
         * @return the field name
         */
        public String getField() {
            return field;
        }

        /**
         * Gets the error message.
         *
         * @return the error message
         */
        public String getMessage() {
            return message;
        }
    }
}
