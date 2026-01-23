package com.fulfilment.application.monolith.common.exception;

/**
 * Exception thrown when a business rule is violated.
 * 
 * <p>
 * This exception is used to signal violations of domain-specific business rules
 * that are enforced by the application logic. Unlike validation exceptions
 * which deal
 * with data format and constraints, business rule exceptions deal with logical
 * constraints
 * and workflow rules.
 * </p>
 * 
 * <p>
 * <b>Examples of Business Rules:</b>
 * </p>
 * <ul>
 * <li>Duplicate business unit code</li>
 * <li>Maximum warehouse capacity exceeded</li>
 * <li>Maximum number of warehouses per location reached</li>
 * <li>Stock exceeds warehouse capacity</li>
 * <li>Cannot replace warehouse with insufficient capacity</li>
 * </ul>
 * 
 * <p>
 * <b>HTTP Status:</b> Typically mapped to 422 Unprocessable Entity or 409
 * Conflict
 * </p>
 * 
 * <p>
 * <b>Example Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * if (existingWarehouse != null) {
 *     throw new BusinessRuleException(
 *             "Business unit code already exists: " + code,
 *             "DUPLICATE_BUSINESS_UNIT_CODE");
 * }
 * }</pre>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
public class BusinessRuleException extends WarehouseException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new business rule exception with the specified detail message.
     *
     * @param message the detail message explaining the business rule violation
     */
    public BusinessRuleException(String message) {
        super(message, "BUSINESS_RULE_VIOLATION");
    }

    /**
     * Constructs a new business rule exception with the specified detail message
     * and error code.
     *
     * @param message   the detail message explaining the business rule violation
     * @param errorCode the specific business rule error code
     */
    public BusinessRuleException(String message, String errorCode) {
        super(message, errorCode);
    }

    /**
     * Constructs a new business rule exception with the specified detail message
     * and cause.
     *
     * @param message the detail message explaining the business rule violation
     * @param cause   the underlying cause of this exception
     */
    public BusinessRuleException(String message, Throwable cause) {
        super(message, "BUSINESS_RULE_VIOLATION", cause);
    }

    /**
     * Constructs a new business rule exception with the specified detail message,
     * error code, and cause.
     *
     * @param message   the detail message explaining the business rule violation
     * @param errorCode the specific business rule error code
     * @param cause     the underlying cause of this exception
     */
    public BusinessRuleException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
}
