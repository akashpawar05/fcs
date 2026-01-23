package com.fulfilment.application.monolith.common.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ValidationExceptionFieldErrorTest {

    @Test
    public void testFieldErrorCreation() {
        ValidationException.FieldError error = new ValidationException.FieldError("testField", "Test error message");
        assertEquals("testField", error.getField());
        assertEquals("Test error message", error.getMessage());
    }

    @Test
    public void testFieldErrorWithNullField() {
        ValidationException.FieldError error = new ValidationException.FieldError(null, "Error");
        assertNull(error.getField());
        assertEquals("Error", error.getMessage());
    }

    @Test
    public void testFieldErrorWithNullMessage() {
        ValidationException.FieldError error = new ValidationException.FieldError("field", null);
        assertEquals("field", error.getField());
        assertNull(error.getMessage());
    }
}
