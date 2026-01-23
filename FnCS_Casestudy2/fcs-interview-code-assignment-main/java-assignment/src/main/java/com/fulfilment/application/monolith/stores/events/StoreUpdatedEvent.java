package com.fulfilment.application.monolith.stores.events;

import com.fulfilment.application.monolith.stores.Store;

/**
 * Event fired after a store has been successfully updated and committed to the
 * database.
 * 
 * <p>
 * This event is used to trigger post-transaction operations such as notifying
 * external systems (e.g., legacy store management system) about the store
 * update.
 * </p>
 * 
 * <p>
 * <b>Event Flow:</b>
 * </p>
 * <ol>
 * <li>Store entity is updated in database</li>
 * <li>Transaction is committed</li>
 * <li>StoreUpdatedEvent is fired</li>
 * <li>Event observers are notified (e.g., legacy system integration)</li>
 * </ol>
 * 
 * <p>
 * <b>Use Cases:</b>
 * </p>
 * <ul>
 * <li>Full update (PUT operation)</li>
 * <li>Partial update (PATCH operation)</li>
 * </ul>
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
 * @see StoreCreatedEvent
 * @see StoreEventHandler
 */
public class StoreUpdatedEvent {

    /**
     * The store that was updated.
     */
    private final Store store;

    /**
     * Constructs a new store updated event.
     *
     * @param store the store that was updated
     * @throws NullPointerException if store is null
     */
    public StoreUpdatedEvent(Store store) {
        if (store == null) {
            throw new NullPointerException("Store cannot be null");
        }
        this.store = store;
    }

    /**
     * Gets the store that was updated.
     *
     * @return the updated store
     */
    public Store getStore() {
        return store;
    }

    @Override
    public String toString() {
        return "StoreUpdatedEvent{" +
                "storeId=" + (store != null ? store.id : null) +
                ", storeName='" + (store != null ? store.name : null) + '\'' +
                '}';
    }
}
