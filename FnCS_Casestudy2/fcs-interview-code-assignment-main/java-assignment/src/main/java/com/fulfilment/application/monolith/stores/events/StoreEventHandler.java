package com.fulfilment.application.monolith.stores.events;

import com.fulfilment.application.monolith.stores.LegacyStoreManagerGateway;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

/**
 * Event handler for Store-related events.
 * 
 * <p>
 * This handler observes CDI events related to Store operations and performs
 * post-transaction processing. The key responsibility is to notify the legacy
 * store management system AFTER the database transaction has been successfully
 * committed.
 * </p>
 * 
 * <p>
 * <b>Transaction Safety:</b>
 * </p>
 * <p>
 * All event handlers use
 * {@code @Observes(during = TransactionPhase.AFTER_SUCCESS)}
 * to ensure that the legacy system is only notified after the database changes
 * have been
 * successfully committed. This prevents the legacy system from receiving
 * notifications
 * about changes that might be rolled back.
 * </p>
 * 
 * <p>
 * <b>Error Handling:</b>
 * </p>
 * <p>
 * If the legacy system notification fails, the error is logged but does not
 * affect
 * the database transaction (which has already been committed). This is a design
 * decision
 * to prevent legacy system issues from blocking primary operations.
 * </p>
 * 
 * <p>
 * <b>Design Pattern:</b> Observer Pattern (CDI Events)
 * </p>
 * <p>
 * <b>Concurrency:</b> Thread-safe (ApplicationScoped)
 * </p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 * @see StoreCreatedEvent
 * @see StoreUpdatedEvent
 */
@ApplicationScoped
public class StoreEventHandler {

    private static final Logger LOGGER = Logger.getLogger(StoreEventHandler.class);

    @Inject
    LegacyStoreManagerGateway legacyStoreManagerGateway;

    /**
     * Handles store created events after successful transaction commit.
     * 
     * <p>
     * This method is automatically invoked by the CDI container after a store
     * creation transaction has been successfully committed. It notifies the legacy
     * system about the new store.
     * </p>
     * 
     * <p>
     * <b>Transaction Phase:</b> AFTER_SUCCESS - Only called if transaction commits
     * successfully
     * </p>
     *
     * @param event the store created event containing the new store
     */
    public void onStoreCreated(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreCreatedEvent event) {
        LOGGER.infof("Handling store created event: %s", event);

        try {
            legacyStoreManagerGateway.createStoreOnLegacySystem(event.getStore());
            LOGGER.infof("Successfully notified legacy system about store creation: %s", event.getStore().id);
        } catch (Exception e) {
            // Log error but don't throw - transaction is already committed
            LOGGER.errorf(e, "Failed to notify legacy system about store creation: %s", event.getStore().id);
        }
    }

    /**
     * Handles store updated events after successful transaction commit.
     * 
     * <p>
     * This method is automatically invoked by the CDI container after a store
     * update transaction has been successfully committed. It notifies the legacy
     * system about the store changes.
     * </p>
     * 
     * <p>
     * <b>Transaction Phase:</b> AFTER_SUCCESS - Only called if transaction commits
     * successfully
     * </p>
     *
     * @param event the store updated event containing the updated store
     */
    public void onStoreUpdated(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreUpdatedEvent event) {
        LOGGER.infof("Handling store updated event: %s", event);

        try {
            legacyStoreManagerGateway.updateStoreOnLegacySystem(event.getStore());
            LOGGER.infof("Successfully notified legacy system about store update: %s", event.getStore().id);
        } catch (Exception e) {
            // Log error but don't throw - transaction is already committed
            LOGGER.errorf(e, "Failed to notify legacy system about store update: %s", event.getStore().id);
        }
    }
}
