package com.fulfilment.application.monolith.common.exception;

/**
 * Base exception class for all warehouse-related business exceptions.
 * 
 * <p>This exception serves as the parent for all custom exceptions in the warehouse management system.
 * It provides a consistent error handling mechanism with error codes and detailed messages.</p>
 * 
 * <p><b>Design Pattern:</b> Exception Hierarchy Pattern</p>
 * <p><b>Thread Safety:</b> Immutable and thread-safe</p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
public class WarehouseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Error code for categorizing the exception type.
     * Used for client-side error handling and logging.
     */
    private final String errorCode;

    /**
     * Constructs a new warehouse exception with the specified detail message.
     *
     * @param message the detail message explaining the exception
     */
    public WarehouseException(String message) {
        super(message);
        this.errorCode = "WAREHOUSE_ERROR";
    }

    /**
     * Constructs a new warehouse exception with the specified detail message and error code.
     *
     * @param message the detail message explaining the exception
     * @param errorCode the error code for categorizing the exception
     */
    public WarehouseException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Constructs a new warehouse exception with the specified detail message and cause.
     *
     * @param message the detail message explaining the exception
     * @param cause the cause of this exception
     */
    public WarehouseException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "WAREHOUSE_ERROR";
    }

    /**
     * Constructs a new warehouse exception with the specified detail message, error code, and cause.
     *
     * @param message the detail message explaining the exception
     * @param errorCode the error code for categorizing the exception
     * @param cause the cause of this exception
     */
    public WarehouseException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Gets the error code associated with this exception.
     *
     * @return the error code
     */
    public String getErrorCode() {
        return errorCode;
    }
}
