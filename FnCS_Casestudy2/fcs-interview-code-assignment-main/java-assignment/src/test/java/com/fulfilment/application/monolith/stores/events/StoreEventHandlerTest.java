package com.fulfilment.application.monolith.stores.events;

import com.fulfilment.application.monolith.stores.Store;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class StoreEventHandlerTest {

    @Test
    @DisplayName("Should create StoreCreatedEvent with correct data")
    public void testStoreCreatedEventCreation() {
        Store store = new Store();
        store.id = 3L;
        store.name = "Event Test Store";
        store.quantityProductsInStock = 75;

        StoreCreatedEvent event = new StoreCreatedEvent(store);

        assertNotNull(event.getStore());
        assertEquals(3L, event.getStore().id);
        assertEquals("Event Test Store", event.getStore().name);
        assertEquals(75, event.getStore().quantityProductsInStock);
    }

    @Test
    @DisplayName("Should create StoreUpdatedEvent with correct data")
    public void testStoreUpdatedEventCreation() {
        Store store = new Store();
        store.id = 4L;
        store.name = "Updated Event Store";
        store.quantityProductsInStock = 200;

        StoreUpdatedEvent event = new StoreUpdatedEvent(store);

        assertNotNull(event.getStore());
        assertEquals(4L, event.getStore().id);
        assertEquals("Updated Event Store", event.getStore().name);
        assertEquals(200, event.getStore().quantityProductsInStock);
    }

    @Test
    @DisplayName("Should throw NullPointerException when creating event with null store")
    public void testStoreCreatedEventWithNullStore() {
        assertThrows(NullPointerException.class, () -> {
            new StoreCreatedEvent(null);
        });
    }

    @Test
    @DisplayName("Should throw NullPointerException when creating updated event with null store")
    public void testStoreUpdatedEventWithNullStore() {
        assertThrows(NullPointerException.class, () -> {
            new StoreUpdatedEvent(null);
        });
    }

    @Test
    @DisplayName("Should have meaningful toString for StoreCreatedEvent")
    public void testStoreCreatedEventToString() {
        Store store = new Store();
        store.id = 5L;
        store.name = "ToString Test Store";
        store.quantityProductsInStock = 100;

        StoreCreatedEvent event = new StoreCreatedEvent(store);
        String eventString = event.toString();

        assertTrue(eventString.contains("StoreCreatedEvent"));
        assertTrue(eventString.contains("5"));
        assertTrue(eventString.contains("ToString Test Store"));
    }
}
