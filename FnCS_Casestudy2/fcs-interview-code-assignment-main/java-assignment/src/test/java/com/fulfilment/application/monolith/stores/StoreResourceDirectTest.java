package com.fulfilment.application.monolith.stores;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class StoreResourceDirectTest {

    @Inject
    StoreResource storeResource;

    @Test
    @Transactional
    @DisplayName("Should get all stores")
    public void testGetAllStores() {
        var stores = storeResource.get();
        assertNotNull(stores);
    }

    @Test
    @Transactional
    @DisplayName("Should create store successfully")
    public void testCreateStore() {
        Store store = new Store();
        store.name = "Direct Test Store " + System.currentTimeMillis();
        store.quantityProductsInStock = 100;

        var response = storeResource.create(store);
        assertEquals(201, response.getStatus());

        Store created = (Store) response.getEntity();
        assertNotNull(created);
        assertNotNull(created.id);
        assertEquals(store.name, created.name);
    }

    @Test
    @Transactional
    @DisplayName("Should fail to create store with ID already set")
    public void testCreateStoreWithIdSet() {
        Store store = new Store();
        store.id = 999L;
        store.name = "Invalid Store";
        store.quantityProductsInStock = 50;

        assertThrows(WebApplicationException.class, () -> {
            storeResource.create(store);
        });
    }

    @Test
    @Transactional
    @DisplayName("Should get single store by ID")
    public void testGetSingleStore() {
        // First create a store
        Store store = new Store();
        store.name = "Get Single Test " + System.currentTimeMillis();
        store.quantityProductsInStock = 75;

        var response = storeResource.create(store);
        Store created = (Store) response.getEntity();

        // Then retrieve it
        Store found = storeResource.getSingle(created.id);
        assertNotNull(found);
        assertEquals(created.id, found.id);
        assertEquals(created.name, found.name);
    }

    @Test
    @Transactional
    @DisplayName("Should throw 404 for non-existent store")
    public void testGetNonExistentStore() {
        assertThrows(WebApplicationException.class, () -> {
            storeResource.getSingle(999999L);
        });
    }

    @Test
    @Transactional
    @DisplayName("Should update store successfully")
    public void testUpdateStore() {
        // Create a store
        Store store = new Store();
        store.name = "Update Test " + System.currentTimeMillis();
        store.quantityProductsInStock = 50;

        var response = storeResource.create(store);
        Store created = (Store) response.getEntity();

        // Update it
        created.name = "Updated Name";
        created.quantityProductsInStock = 150;

        Store updated = storeResource.update(created.id, created);
        assertEquals("Updated Name", updated.name);
        assertEquals(150, updated.quantityProductsInStock);
    }

    @Test
    @Transactional
    @DisplayName("Should fail to update non-existent store")
    public void testUpdateNonExistentStore() {
        Store store = new Store();
        store.name = "Non-existent";
        store.quantityProductsInStock = 50;

        assertThrows(WebApplicationException.class, () -> {
            storeResource.update(999999L, store);
        });
    }

    @Test
    @Transactional
    @DisplayName("Should fail to update store without name")
    public void testUpdateStoreWithoutName() {
        // Create a store
        Store store = new Store();
        store.name = "Update Validation Test " + System.currentTimeMillis();
        store.quantityProductsInStock = 50;

        var response = storeResource.create(store);
        Store created = (Store) response.getEntity();

        // Try to update without name
        created.name = null;

        assertThrows(WebApplicationException.class, () -> {
            storeResource.update(created.id, created);
        });
    }

    @Test
    @Transactional
    @DisplayName("Should delete store successfully")
    public void testDeleteStore() {
        // Create a store
        Store store = new Store();
        store.name = "Delete Test " + System.currentTimeMillis();
        store.quantityProductsInStock = 25;

        var response = storeResource.create(store);
        Store created = (Store) response.getEntity();

        // Delete it
        storeResource.delete(created.id);

        // Verify it's deleted
        assertThrows(WebApplicationException.class, () -> {
            storeResource.getSingle(created.id);
        });
    }

    @Test
    @Transactional
    @DisplayName("Should fail to delete non-existent store")
    public void testDeleteNonExistentStore() {
        assertThrows(WebApplicationException.class, () -> {
            storeResource.delete(999999L);
        });
    }
}
