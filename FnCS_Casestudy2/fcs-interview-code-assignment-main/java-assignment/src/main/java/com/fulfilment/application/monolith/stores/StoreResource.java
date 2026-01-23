package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fulfilment.application.monolith.stores.events.StoreCreatedEvent;
import com.fulfilment.application.monolith.stores.events.StoreUpdatedEvent;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import org.jboss.logging.Logger;

/**
 * REST resource for managing Store entities.
 * 
 * <p>
 * This resource provides CRUD operations for stores and ensures that changes
 * are properly synchronized with the legacy store management system using CDI
 * events.
 * </p>
 * 
 * <p>
 * <b>Transaction Safety:</b> All modification operations use CDI events to
 * ensure
 * that legacy system notifications happen AFTER the database transaction has
 * been
 * successfully committed. This prevents the legacy system from receiving
 * notifications
 * about changes that might be rolled back.
 * </p>
 * 
 * <p>
 * <b>Endpoints:</b>
 * </p>
 * <ul>
 * <li>GET /store - List all stores</li>
 * <li>GET /store/{id} - Get a single store</li>
 * <li>POST /store - Create a new store</li>
 * <li>PUT /store/{id} - Update a store (full update)</li>
 * <li>PATCH /store/{id} - Update a store (partial update)</li>
 * <li>DELETE /store/{id} - Delete a store</li>
 * </ul>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
@Path("store")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class StoreResource {

  /**
   * CDI event for store creation.
   * Fired after successful transaction commit.
   */
  @Inject
  Event<StoreCreatedEvent> storeCreatedEvent;

  /**
   * CDI event for store updates.
   * Fired after successful transaction commit.
   */
  @Inject
  Event<StoreUpdatedEvent> storeUpdatedEvent;

  private static final Logger LOGGER = Logger.getLogger(StoreResource.class.getName());

  @GET
  public List<Store> get() {
    return Store.listAll(Sort.by("name"));
  }

  @GET
  @Path("{id}")
  public Store getSingle(Long id) {
    Store entity = Store.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    return entity;
  }

  /**
   * Creates a new store.
   * 
   * <p>
   * After successfully persisting the store to the database and committing the
   * transaction,
   * a {@link StoreCreatedEvent} is fired to notify observers (e.g., legacy system
   * integration).
   * </p>
   *
   * @param store the store to create
   * @return HTTP 201 Created with the created store
   * @throws WebApplicationException if ID is set on request (422)
   */
  @POST
  @Transactional
  public Response create(Store store) {
    if (store.id != null) {
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }

    store.persist();

    // Fire event - observers will be notified AFTER transaction commits
    storeCreatedEvent.fire(new StoreCreatedEvent(store));
    LOGGER.infof("Store created with ID: %s, event fired for post-commit processing", store.id);

    return Response.ok(store).status(201).build();
  }

  /**
   * Updates an existing store (full update).
   * 
   * <p>
   * After successfully updating the store in the database and committing the
   * transaction,
   * a {@link StoreUpdatedEvent} is fired to notify observers (e.g., legacy system
   * integration).
   * </p>
   *
   * @param id           the ID of the store to update
   * @param updatedStore the updated store data
   * @return the updated store entity
   * @throws WebApplicationException if store name is not set (422) or store not
   *                                 found (404)
   */
  @PUT
  @Path("{id}")
  @Transactional
  public Store update(Long id, Store updatedStore) {
    if (updatedStore.name == null) {
      throw new WebApplicationException("Store Name was not set on request.", 422);
    }

    Store entity = Store.findById(id);

    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }

    entity.name = updatedStore.name;
    entity.quantityProductsInStock = updatedStore.quantityProductsInStock;

    // Fire event - observers will be notified AFTER transaction commits
    storeUpdatedEvent.fire(new StoreUpdatedEvent(entity));
    LOGGER.infof("Store updated with ID: %s, event fired for post-commit processing", entity.id);

    return entity;
  }

  /**
   * Partially updates an existing store.
   * 
   * <p>
   * After successfully updating the store in the database and committing the
   * transaction,
   * a {@link StoreUpdatedEvent} is fired to notify observers (e.g., legacy system
   * integration).
   * </p>
   *
   * @param id           the ID of the store to update
   * @param updatedStore the partial store data
   * @return the updated store entity
   * @throws WebApplicationException if store name is not set (422) or store not
   *                                 found (404)
   */
  @PATCH
  @Path("{id}")
  @Transactional
  public Store patch(Long id, Store updatedStore) {
    if (updatedStore.name == null) {
      throw new WebApplicationException("Store Name was not set on request.", 422);
    }

    Store entity = Store.findById(id);

    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }

    if (entity.name != null) {
      entity.name = updatedStore.name;
    }

    if (entity.quantityProductsInStock != 0) {
      entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    }

    // Fire event - observers will be notified AFTER transaction commits
    storeUpdatedEvent.fire(new StoreUpdatedEvent(entity));
    LOGGER.infof("Store patched with ID: %s, event fired for post-commit processing", entity.id);

    return entity;
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    Store entity = Store.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    entity.delete();
    return Response.status(204).build();
  }

  @Provider
  public static class ErrorMapper implements ExceptionMapper<Exception> {

    @Inject
    ObjectMapper objectMapper;

    @Override
    public Response toResponse(Exception exception) {
      LOGGER.error("Failed to handle request", exception);

      int code = 500;
      if (exception instanceof WebApplicationException) {
        code = ((WebApplicationException) exception).getResponse().getStatus();
      }

      ObjectNode exceptionJson = objectMapper.createObjectNode();
      exceptionJson.put("exceptionType", exception.getClass().getName());
      exceptionJson.put("code", code);

      if (exception.getMessage() != null) {
        exceptionJson.put("error", exception.getMessage());
      }

      return Response.status(code).entity(exceptionJson).build();
    }
  }
}
