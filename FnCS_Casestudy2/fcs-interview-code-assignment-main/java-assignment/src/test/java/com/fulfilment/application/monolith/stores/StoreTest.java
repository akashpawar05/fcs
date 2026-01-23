package com.fulfilment.application.monolith.stores;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

public class StoreTest {

    @Test
    @DisplayName("Should create store with all fields")
    public void testStoreCreation() {
        Store store = new Store();
        store.id = 1L;
        store.name = "Test Store";
        store.quantityProductsInStock = 100;

        assertEquals(1L, store.id);
        assertEquals("Test Store", store.name);
        assertEquals(100, store.quantityProductsInStock);
    }

    @Test
    @DisplayName("Should allow null values")
    public void testStoreWithNulls() {
        Store store = new Store();
        assertNull(store.id);
        assertNull(store.name);
        // quantityProductsInStock may have a default value
    }

    @Test
    @DisplayName("Should set and get all properties")
    public void testStoreProperties() {
        Store store = new Store();

        store.id = 999L;
        assertEquals(999L, store.id);

        store.name = "Property Test";
        assertEquals("Property Test", store.name);

        store.quantityProductsInStock = 500;
        assertEquals(500, store.quantityProductsInStock);
    }
}
