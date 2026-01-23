package com.fulfilment.application.monolith.stores.events;

import com.fulfilment.application.monolith.stores.Store;

/**
 * Event fired after a store has been successfully created and committed to the
 * database.
 * 
 * <p>
 * This event is used to trigger post-transaction operations such as notifying
 * external systems (e.g., legacy store management system) about the new store.
 * </p>
 * 
 * <p>
 * <b>Event Flow:</b>
 * </p>
 * <ol>
 * <li>Store entity is persisted to database</li>
 * <li>Transaction is committed</li>
 * <li>StoreCreatedEvent is fired</li>
 * <li>Event observers are notified (e.g., legacy system integration)</li>
 * </ol>
 * 
 * <p>
 * <b>Design Pattern:</b> Observer Pattern (CDI Events)
 * </p>
 * <p>
 * <b>Thread Safety:</b> Immutable and thread-safe
 * </p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 * @see StoreUpdatedEvent
 * @see StoreEventHandler
 */
public class StoreCreatedEvent {

    /**
     * The store that was created.
     */
    private final Store store;

    /**
     * Constructs a new store created event.
     *
     * @param store the store that was created
     * @throws NullPointerException if store is null
     */
    public StoreCreatedEvent(Store store) {
        if (store == null) {
            throw new NullPointerException("Store cannot be null");
        }
        this.store = store;
    }

    /**
     * Gets the store that was created.
     *
     * @return the created store
     */
    public Store getStore() {
        return store;
    }

    @Override
    public String toString() {
        return "StoreCreatedEvent{" +
                "storeId=" + (store != null ? store.id : null) +
                ", storeName='" + (store != null ? store.name : null) + '\'' +
                '}';
    }
}
