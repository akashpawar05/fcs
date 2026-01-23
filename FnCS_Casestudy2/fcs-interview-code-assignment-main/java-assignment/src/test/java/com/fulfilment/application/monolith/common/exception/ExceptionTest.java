package com.fulfilment.application.monolith.common.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

public class ExceptionTest {

    @Test
    @DisplayName("Should create ValidationException with message")
    public void testValidationException() {
        ValidationException ex = new ValidationException("Validation failed");
        assertEquals("Validation failed", ex.getMessage());
        assertEquals("VALIDATION_ERROR", ex.getErrorCode());
    }

    @Test
    @DisplayName("Should create ValidationException with field errors")
    public void testValidationExceptionWithFields() {
        ValidationException ex = new ValidationException("Validation failed");
        ex.addFieldError("field1", "Error 1");
        ex.addFieldError("field2", "Error 2");
        
        assertEquals(2, ex.getFieldErrors().size());
        assertTrue(ex.hasFieldErrors());
    }

    @Test
    @DisplayName("Should create BusinessRuleException with message")
    public void testBusinessRuleException() {
        BusinessRuleException ex = new BusinessRuleException("Rule violated");
        assertEquals("Rule violated", ex.getMessage());
        assertEquals("BUSINESS_RULE_VIOLATION", ex.getErrorCode());
    }

    @Test
    @DisplayName("Should create BusinessRuleException with custom error code")
    public void testBusinessRuleExceptionWithCode() {
        BusinessRuleException ex = new BusinessRuleException("Rule violated", "CUSTOM_CODE");
        assertEquals("Rule violated", ex.getMessage());
        assertEquals("CUSTOM_CODE", ex.getErrorCode());
    }

    @Test
    @DisplayName("Should create ResourceNotFoundException")
    public void testResourceNotFoundException() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Warehouse", "code", "WH-001");
        assertEquals("Warehouse", ex.getResourceType());
        assertEquals("code", ex.getIdentifier());
        assertEquals("WH-001", ex.getIdentifierValue());
    }

    @Test
    @DisplayName("Should create WarehouseException with message")
    public void testWarehouseException() {
        WarehouseException ex = new WarehouseException("Warehouse error");
        assertEquals("Warehouse error", ex.getMessage());
        assertEquals("WAREHOUSE_ERROR", ex.getErrorCode());
    }
}
