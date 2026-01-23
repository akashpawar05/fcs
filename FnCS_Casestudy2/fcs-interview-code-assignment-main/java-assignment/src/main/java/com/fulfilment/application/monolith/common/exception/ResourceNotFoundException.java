package com.fulfilment.application.monolith.common.exception;

/**
 * Exception thrown when a requested resource cannot be found.
 * 
 * <p>
 * This exception is used to signal that a requested entity or resource does not
 * exist
 * in the system. It is typically mapped to HTTP 404 Not Found status.
 * </p>
 * 
 * <p>
 * <b>Use Cases:</b>
 * </p>
 * <ul>
 * <li>Warehouse not found by business unit code</li>
 * <li>Location not found by identifier</li>
 * <li>Store not found by ID</li>
 * <li>Product not found by ID</li>
 * </ul>
 * 
 * <p>
 * <b>HTTP Status:</b> 404 Not Found
 * </p>
 * 
 * <p>
 * <b>Example Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * Warehouse warehouse = warehouseStore.findByBusinessUnitCode(code);
 * if (warehouse == null) {
 *     throw new ResourceNotFoundException(
 *             "Warehouse",
 *             "businessUnitCode",
 *             code);
 * }
 * }</pre>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
public class ResourceNotFoundException extends WarehouseException {

    private static final long serialVersionUID = 1L;

    private final String resourceType;
    private final String identifier;
    private final Object identifierValue;

    /**
     * Constructs a new resource not found exception with the specified detail
     * message.
     *
     * @param message the detail message explaining what resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
        this.resourceType = null;
        this.identifier = null;
        this.identifierValue = null;
    }

    /**
     * Constructs a new resource not found exception with resource details.
     *
     * @param resourceType    the type of resource that was not found (e.g.,
     *                        "Warehouse", "Store")
     * @param identifier      the identifier field name (e.g., "businessUnitCode",
     *                        "id")
     * @param identifierValue the value of the identifier that was searched for
     */
    public ResourceNotFoundException(String resourceType, String identifier, Object identifierValue) {
        super(String.format("%s not found with %s: %s", resourceType, identifier, identifierValue),
                "RESOURCE_NOT_FOUND");
        this.resourceType = resourceType;
        this.identifier = identifier;
        this.identifierValue = identifierValue;
    }

    /**
     * Gets the type of resource that was not found.
     *
     * @return the resource type
     */
    public String getResourceType() {
        return resourceType;
    }

    /**
     * Gets the identifier field name.
     *
     * @return the identifier field name
     */
    public String getIdentifier() {
        return identifier;
    }

    /**
     * Gets the identifier value that was searched for.
     *
     * @return the identifier value
     */
    public Object getIdentifierValue() {
        return identifierValue;
    }
}
