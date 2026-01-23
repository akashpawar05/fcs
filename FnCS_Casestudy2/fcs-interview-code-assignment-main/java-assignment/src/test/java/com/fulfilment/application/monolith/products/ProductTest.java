package com.fulfilment.application.monolith.products;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {

    @Test
    @DisplayName("Should create product with all fields")
    public void testProductCreation() {
        Product product = new Product();
        product.id = 1L;
        product.name = "Test Product";
        product.description = "Test Description";

        assertEquals(1L, product.id);
        assertEquals("Test Product", product.name);
        assertEquals("Test Description", product.description);
    }

    @Test
    @DisplayName("Should allow null values")
    public void testProductWithNulls() {
        Product product = new Product();
        assertNull(product.id);
        assertNull(product.name);
        assertNull(product.description);
    }

    @Test
    @DisplayName("Should set and get properties")
    public void testProductProperties() {
        Product product = new Product();

        product.id = 999L;
        assertEquals(999L, product.id);

        product.name = "Updated Name";
        assertEquals("Updated Name", product.name);

        product.description = "Updated Description";
        assertEquals("Updated Description", product.description);
    }
}
