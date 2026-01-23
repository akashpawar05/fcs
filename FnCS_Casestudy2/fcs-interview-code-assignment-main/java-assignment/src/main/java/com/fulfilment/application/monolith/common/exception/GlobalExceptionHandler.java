package com.fulfilment.application.monolith.common.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Global exception handler for the warehouse management system.
 * 
 * <p>
 * This class provides centralized exception handling for all REST endpoints,
 * ensuring consistent error responses across the application. It maps different
 * exception types to appropriate HTTP status codes and error response formats.
 * </p>
 * 
 * <p>
 * <b>Exception Mapping:</b>
 * </p>
 * <ul>
 * <li>{@link ResourceNotFoundException} → 404 Not Found</li>
 * <li>{@link ValidationException} → 400 Bad Request</li>
 * <li>{@link BusinessRuleException} → 422 Unprocessable Entity</li>
 * <li>{@link WarehouseException} → 500 Internal Server Error</li>
 * <li>{@link WebApplicationException} → Status from exception</li>
 * <li>Other exceptions → 500 Internal Server Error</li>
 * </ul>
 * 
 * <p>
 * <b>Error Response Format:</b>
 * </p>
 * 
 * <pre>{@code
 * {
 *   "timestamp": "2026-01-23T00:20:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Warehouse not found with businessUnitCode: WH-001",
 *   "errorCode": "RESOURCE_NOT_FOUND",
 *   "path": "/api/warehouse/WH-001"
 * }
 * }</pre>
 * 
 * <p>
 * <b>Design Pattern:</b> Exception Mapper Pattern (JAX-RS)
 * </p>
 * <p>
 * <b>Thread Safety:</b> Thread-safe (stateless)
 * </p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionHandler.class);

    @Inject
    ObjectMapper objectMapper;

    /**
     * Maps an exception to an HTTP response.
     * 
     * <p>
     * This method determines the appropriate HTTP status code and creates
     * a structured error response based on the exception type.
     * </p>
     *
     * @param exception the exception to be mapped
     * @return HTTP response with error details
     */
    @Override
    public Response toResponse(Exception exception) {
        LOGGER.error("Exception occurred during request processing", exception);

        int statusCode;
        String errorType;
        String errorCode;

        // Determine status code and error type based on exception
        if (exception instanceof ResourceNotFoundException) {
            statusCode = 404;
            errorType = "Not Found";
            errorCode = ((ResourceNotFoundException) exception).getErrorCode();
        } else if (exception instanceof ValidationException) {
            statusCode = 400;
            errorType = "Bad Request";
            errorCode = ((ValidationException) exception).getErrorCode();
        } else if (exception instanceof BusinessRuleException) {
            statusCode = 422;
            errorType = "Unprocessable Entity";
            errorCode = ((BusinessRuleException) exception).getErrorCode();
        } else if (exception instanceof WarehouseException) {
            statusCode = 500;
            errorType = "Internal Server Error";
            errorCode = ((WarehouseException) exception).getErrorCode();
        } else if (exception instanceof WebApplicationException) {
            statusCode = ((WebApplicationException) exception).getResponse().getStatus();
            errorType = getErrorTypeFromStatus(statusCode);
            errorCode = "WEB_APPLICATION_ERROR";
        } else {
            statusCode = 500;
            errorType = "Internal Server Error";
            errorCode = "INTERNAL_ERROR";
        }

        // Build error response
        ObjectNode errorResponse = objectMapper.createObjectNode();
        errorResponse.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        errorResponse.put("status", statusCode);
        errorResponse.put("error", errorType);
        errorResponse.put("message", exception.getMessage());
        errorResponse.put("errorCode", errorCode);

        // Add field errors for validation exceptions
        if (exception instanceof ValidationException) {
            ValidationException validationException = (ValidationException) exception;
            if (validationException.hasFieldErrors()) {
                ArrayNode fieldErrors = errorResponse.putArray("fieldErrors");
                validationException.getFieldErrors().forEach(fieldError -> {
                    ObjectNode fieldErrorNode = objectMapper.createObjectNode();
                    fieldErrorNode.put("field", fieldError.getField());
                    fieldErrorNode.put("message", fieldError.getMessage());
                    fieldErrors.add(fieldErrorNode);
                });
            }
        }

        // Add resource details for not found exceptions
        if (exception instanceof ResourceNotFoundException) {
            ResourceNotFoundException notFoundException = (ResourceNotFoundException) exception;
            if (notFoundException.getResourceType() != null) {
                errorResponse.put("resourceType", notFoundException.getResourceType());
                errorResponse.put("identifier", notFoundException.getIdentifier());
                errorResponse.put("identifierValue", String.valueOf(notFoundException.getIdentifierValue()));
            }
        }

        return Response.status(statusCode).entity(errorResponse).build();
    }

    /**
     * Gets the error type description from HTTP status code.
     *
     * @param statusCode the HTTP status code
     * @return the error type description
     */
    private String getErrorTypeFromStatus(int statusCode) {
        return switch (statusCode) {
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 409 -> "Conflict";
            case 422 -> "Unprocessable Entity";
            case 500 -> "Internal Server Error";
            case 503 -> "Service Unavailable";
            default -> "Error";
        };
    }
}
