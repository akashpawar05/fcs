package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.common.exception.BusinessRuleException;
import com.fulfilment.application.monolith.common.exception.ResourceNotFoundException;
import com.fulfilment.application.monolith.common.exception.ValidationException;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

/**
 * Use case for replacing an existing warehouse with a new one.
 * 
 * <p>
 * This use case implements the warehouse replacement business process where
 * a company creates a new warehouse in the same area as an existing one and
 * deprecates the old one, reusing the Business Unit Code. This maintains
 * historical tracking while transitioning to the new warehouse.
 * </p>
 * 
 * <p>
 * <b>Replacement Process:</b>
 * </p>
 * <ol>
 * <li>Find the existing warehouse by business unit code</li>
 * <li>Validate the new warehouse can accommodate the old warehouse's stock</li>
 * <li>Validate stock matches between old and new warehouses</li>
 * <li>Archive the old warehouse (set archivedAt timestamp)</li>
 * <li>Create the new warehouse with the same business unit code</li>
 * </ol>
 * 
 * <p>
 * <b>Business Rules Enforced:</b>
 * </p>
 * <ul>
 * <li><b>Capacity Accommodation:</b> New warehouse capacity must be >= old
 * warehouse stock</li>
 * <li><b>Stock Matching:</b> New warehouse stock must equal old warehouse
 * stock</li>
 * <li><b>Business Unit Code Reuse:</b> Same code is used to maintain
 * history</li>
 * </ul>
 * 
 * <p>
 * <b>Example Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * Warehouse newWarehouse = new Warehouse();
 * newWarehouse.businessUnitCode = "WH-001"; // Same as old warehouse
 * newWarehouse.location = "AMSTERDAM-001";
 * newWarehouse.capacity = 60; // Must be >= old stock
 * newWarehouse.stock = 45; // Must match old stock
 * 
 * replaceWarehouseUseCase.replace(newWarehouse);
 * }</pre>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private static final Logger LOGGER = Logger.getLogger(ReplaceWarehouseUseCase.class);

  private final WarehouseStore warehouseStore;
  private final WarehouseRepository warehouseRepository;

  /**
   * Constructs a new replace warehouse use case.
   *
   * @param warehouseStore      the warehouse store for persistence operations
   * @param warehouseRepository the warehouse repository for queries
   */
  @Inject
  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, WarehouseRepository warehouseRepository) {
    this.warehouseStore = warehouseStore;
    this.warehouseRepository = warehouseRepository;
  }

  /**
   * Replaces an existing warehouse with a new one.
   * 
   * <p>
   * This method archives the old warehouse and creates a new one with the
   * same business unit code, maintaining historical continuity.
   * </p>
   *
   * @param newWarehouse the new warehouse to create (must have same business unit
   *                     code as old)
   * @throws ValidationException       if input validation fails
   * @throws ResourceNotFoundException if old warehouse doesn't exist
   * @throws BusinessRuleException     if business rules are violated
   */
  @Override
  public void replace(Warehouse newWarehouse) {
    LOGGER.infof("Replacing warehouse with business unit code: %s", newWarehouse.businessUnitCode);

    // Input validation
    validateInput(newWarehouse);

    // Find the existing warehouse
    Warehouse oldWarehouse = findExistingWarehouse(newWarehouse.businessUnitCode);

    // Validate capacity can accommodate stock
    validateCapacityAccommodation(newWarehouse, oldWarehouse);

    // Validate stock matching
    validateStockMatching(newWarehouse, oldWarehouse);

    // Archive the old warehouse
    archiveOldWarehouse(oldWarehouse);

    // Create the new warehouse
    createNewWarehouse(newWarehouse);

    LOGGER.infof("Successfully replaced warehouse: %s. Old warehouse archived, new warehouse created.",
        newWarehouse.businessUnitCode);
  }

  /**
   * Validates input parameters.
   *
   * @param warehouse the warehouse to validate
   * @throws ValidationException if validation fails
   */
  private void validateInput(Warehouse warehouse) {
    ValidationException validationException = new ValidationException("Warehouse validation failed");
    boolean hasErrors = false;

    if (warehouse.businessUnitCode == null || warehouse.businessUnitCode.trim().isEmpty()) {
      validationException.addFieldError("businessUnitCode", "Business unit code is required");
      hasErrors = true;
    }

    if (warehouse.location == null || warehouse.location.trim().isEmpty()) {
      validationException.addFieldError("location", "Location is required");
      hasErrors = true;
    }

    if (warehouse.capacity == null || warehouse.capacity <= 0) {
      validationException.addFieldError("capacity", "Capacity must be greater than zero");
      hasErrors = true;
    }

    if (warehouse.stock == null || warehouse.stock < 0) {
      validationException.addFieldError("stock", "Stock cannot be negative");
      hasErrors = true;
    }

    if (hasErrors) {
      throw validationException;
    }
  }

  /**
   * Finds the existing warehouse to be replaced.
   *
   * @param businessUnitCode the business unit code
   * @return the existing warehouse
   * @throws ResourceNotFoundException if warehouse doesn't exist
   */
  private Warehouse findExistingWarehouse(String businessUnitCode) {
    Warehouse existing = warehouseRepository.findActiveByBusinessUnitCode(businessUnitCode);
    if (existing == null) {
      throw new ResourceNotFoundException(
          "Warehouse",
          "businessUnitCode",
          businessUnitCode);
    }
    return existing;
  }

  /**
   * Validates that new warehouse capacity can accommodate old warehouse stock.
   *
   * @param newWarehouse the new warehouse
   * @param oldWarehouse the old warehouse
   * @throws BusinessRuleException if capacity is insufficient
   */
  private void validateCapacityAccommodation(Warehouse newWarehouse, Warehouse oldWarehouse) {
    if (newWarehouse.capacity < oldWarehouse.stock) {
      throw new BusinessRuleException(
          String.format("New warehouse capacity (%d) cannot accommodate old warehouse stock (%d)",
              newWarehouse.capacity, oldWarehouse.stock),
          "INSUFFICIENT_CAPACITY");
    }
  }

  /**
   * Validates that new warehouse stock matches old warehouse stock.
   *
   * @param newWarehouse the new warehouse
   * @param oldWarehouse the old warehouse
   * @throws BusinessRuleException if stocks don't match
   */
  private void validateStockMatching(Warehouse newWarehouse, Warehouse oldWarehouse) {
    if (!newWarehouse.stock.equals(oldWarehouse.stock)) {
      throw new BusinessRuleException(
          String.format("New warehouse stock (%d) must match old warehouse stock (%d)",
              newWarehouse.stock, oldWarehouse.stock),
          "STOCK_MISMATCH");
    }
  }

  /**
   * Archives the old warehouse.
   *
   * @param oldWarehouse the warehouse to archive
   */
  private void archiveOldWarehouse(Warehouse oldWarehouse) {
    oldWarehouse.archivedAt = LocalDateTime.now();
    warehouseStore.update(oldWarehouse);
    LOGGER.infof("Archived old warehouse: %s", oldWarehouse.businessUnitCode);
  }

  /**
   * Creates the new warehouse.
   *
   * @param newWarehouse the new warehouse to create
   */
  private void createNewWarehouse(Warehouse newWarehouse) {
    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null; // Ensure it's not archived
    warehouseStore.create(newWarehouse);
    LOGGER.infof("Created new warehouse: %s", newWarehouse.businessUnitCode);
  }
}
