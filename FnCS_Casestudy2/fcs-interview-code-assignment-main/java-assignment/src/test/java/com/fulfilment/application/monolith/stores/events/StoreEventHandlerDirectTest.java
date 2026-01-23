package com.fulfilment.application.monolith.stores.events;

import com.fulfilment.application.monolith.stores.LegacyStoreManagerGateway;
import com.fulfilment.application.monolith.stores.Store;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class StoreEventHandlerDirectTest {

    @Inject
    StoreEventHandler eventHandler;

    @Inject
    LegacyStoreManagerGateway legacyGateway;

    @Test
    @DisplayName("Should handle store created event")
    public void testHandleStoreCreatedEvent() {
        Store store = new Store();
        store.id = 1L;
        store.name = "Test Store";
        store.quantityProductsInStock = 100;

        StoreCreatedEvent event = new StoreCreatedEvent(store);

        // This should not throw exception
        assertDoesNotThrow(() -> {
            eventHandler.onStoreCreated(event);
        });
    }

    @Test
    @DisplayName("Should handle store updated event")
    public void testHandleStoreUpdatedEvent() {
        Store store = new Store();
        store.id = 2L;
        store.name = "Updated Store";
        store.quantityProductsInStock = 150;

        StoreUpdatedEvent event = new StoreUpdatedEvent(store);

        // This should not throw exception
        assertDoesNotThrow(() -> {
            eventHandler.onStoreUpdated(event);
        });
    }

    @Test
    @DisplayName("Should create legacy store successfully")
    public void testLegacyGatewayCreate() {
        Store store = new Store();
        store.id = 3L;
        store.name = "Legacy Test Store";
        store.quantityProductsInStock = 75;

        // This should not throw exception
        assertDoesNotThrow(() -> {
            legacyGateway.createStoreOnLegacySystem(store);
        });
    }

    @Test
    @DisplayName("Should update legacy store successfully")
    public void testLegacyGatewayUpdate() {
        Store store = new Store();
        store.id = 4L;
        store.name = "Legacy Update Store";
        store.quantityProductsInStock = 200;

        // This should not throw exception
        assertDoesNotThrow(() -> {
            legacyGateway.updateStoreOnLegacySystem(store);
        });
    }
}
