package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * REST API implementation for Warehouse operations.
 * 
 * <p>
 * This class implements the OpenAPI-generated WarehouseResource interface
 * and provides HTTP endpoints for warehouse management operations.
 * </p>
 * 
 * <p>
 * <b>Endpoints:</b>
 * </p>
 * <ul>
 * <li>GET /warehouse - List all warehouses</li>
 * <li>POST /warehouse - Create a new warehouse</li>
 * <li>GET /warehouse/{id} - Get a warehouse by business unit code</li>
 * <li>DELETE /warehouse/{id} - Archive a warehouse</li>
 * <li>PUT /warehouse/{businessUnitCode}/replace - Replace an existing
 * warehouse</li>
 * </ul>
 * 
 * <p>
 * <b>Design Pattern:</b> Adapter Pattern - Adapts domain use cases to REST API
 * </p>
 * <p>
 * <b>Thread Safety:</b> Thread-safe (RequestScoped)
 * </p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  private static final Logger LOGGER = Logger.getLogger(WarehouseResourceImpl.class);

  @Inject
  private WarehouseRepository warehouseRepository;

  @Inject
  private CreateWarehouseOperation createWarehouseOperation;

  @Inject
  private ReplaceWarehouseOperation replaceWarehouseOperation;

  @Inject
  private ArchiveWarehouseOperation archiveWarehouseOperation;

  /**
   * Lists all warehouses in the system.
   * 
   * <p>
   * Returns both active and archived warehouses. Clients can filter
   * based on the archivedAt field if needed.
   * </p>
   *
   * @return list of all warehouses
   */
  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    LOGGER.info("Listing all warehouse units");
    return warehouseRepository.getAll().stream()
        .map(this::toWarehouseResponse)
        .toList();
  }

  /**
   * Creates a new warehouse unit.
   * 
   * <p>
   * This endpoint validates all business rules before creating the warehouse:
   * business unit code uniqueness, location validation, warehouse limits,
   * capacity constraints, and stock validation.
   * </p>
   *
   * @param data the warehouse data to create
   * @return the created warehouse
   * @throws com.fulfilment.application.monolith.common.exception.ValidationException   if
   *                                                                                    validation
   *                                                                                    fails
   * @throws com.fulfilment.application.monolith.common.exception.BusinessRuleException if
   *                                                                                    business
   *                                                                                    rules
   *                                                                                    are
   *                                                                                    violated
   */
  @Override
  @Transactional
  @org.jboss.resteasy.reactive.ResponseStatus(201)
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    LOGGER.infof("Creating new warehouse unit: %s", data.getBusinessUnitCode());

    var warehouse = toDomainWarehouse(data);
    createWarehouseOperation.create(warehouse);

    LOGGER.infof("Successfully created warehouse unit: %s", data.getBusinessUnitCode());
    return toWarehouseResponse(warehouse);
  }

  /**
   * Retrieves a warehouse by its business unit code.
   * 
   * <p>
   * This endpoint searches for both active and archived warehouses.
   * </p>
   *
   * @param id the business unit code of the warehouse
   * @return the warehouse if found
   * @throws com.fulfilment.application.monolith.common.exception.ResourceNotFoundException if
   *                                                                                        warehouse
   *                                                                                        not
   *                                                                                        found
   */
  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    LOGGER.infof("Retrieving warehouse unit by ID: %s", id);

    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse = warehouseRepository
        .findByBusinessUnitCode(id);

    if (warehouse == null) {
      throw new com.fulfilment.application.monolith.common.exception.ResourceNotFoundException(
          "Warehouse",
          "businessUnitCode",
          id);
    }

    return toWarehouseResponse(warehouse);
  }

  /**
   * Archives a warehouse by its business unit code.
   * 
   * <p>
   * This performs a soft delete, setting the archivedAt timestamp
   * while preserving the warehouse data for historical purposes.
   * </p>
   *
   * @param id the business unit code of the warehouse to archive
   * @throws com.fulfilment.application.monolith.common.exception.ResourceNotFoundException if
   *                                                                                        warehouse
   *                                                                                        not
   *                                                                                        found
   */
  @Override
  @Transactional
  public void archiveAWarehouseUnitByID(String id) {
    LOGGER.infof("Archiving warehouse unit by ID: %s", id);

    var warehouse = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    warehouse.businessUnitCode = id;

    archiveWarehouseOperation.archive(warehouse);

    LOGGER.infof("Successfully archived warehouse unit: %s", id);
  }

  /**
   * Replaces an existing warehouse with a new one.
   * 
   * <p>
   * This endpoint archives the old warehouse and creates a new one with
   * the same business unit code. It validates that the new warehouse can
   * accommodate the old warehouse's stock and that stocks match.
   * </p>
   *
   * @param businessUnitCode the business unit code of the warehouse to replace
   * @param data             the new warehouse data
   * @return the newly created warehouse
   * @throws com.fulfilment.application.monolith.common.exception.ResourceNotFoundException if
   *                                                                                        old
   *                                                                                        warehouse
   *                                                                                        not
   *                                                                                        found
   * @throws com.fulfilment.application.monolith.common.exception.BusinessRuleException     if
   *                                                                                        business
   *                                                                                        rules
   *                                                                                        are
   *                                                                                        violated
   */
  @Override
  @Transactional
  public Warehouse replaceTheCurrentActiveWarehouse(String businessUnitCode, @NotNull Warehouse data) {
    LOGGER.infof("Replacing warehouse with business unit code: %s", businessUnitCode);

    // Ensure the business unit code matches
    data.setBusinessUnitCode(businessUnitCode);

    var warehouse = toDomainWarehouse(data);
    replaceWarehouseOperation.replace(warehouse);

    LOGGER.infof("Successfully replaced warehouse: %s", businessUnitCode);
    return toWarehouseResponse(warehouse);
  }

  /**
   * Converts a domain warehouse model to API response model.
   *
   * @param warehouse the domain warehouse
   * @return the API warehouse response
   */
  private Warehouse toWarehouseResponse(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    var response = new Warehouse();
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }

  /**
   * Converts an API warehouse request to domain model.
   *
   * @param apiWarehouse the API warehouse request
   * @return the domain warehouse model
   */
  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomainWarehouse(
      Warehouse apiWarehouse) {
    var warehouse = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    warehouse.businessUnitCode = apiWarehouse.getBusinessUnitCode();
    warehouse.location = apiWarehouse.getLocation();
    warehouse.capacity = apiWarehouse.getCapacity();
    warehouse.stock = apiWarehouse.getStock();
    return warehouse;
  }
}
