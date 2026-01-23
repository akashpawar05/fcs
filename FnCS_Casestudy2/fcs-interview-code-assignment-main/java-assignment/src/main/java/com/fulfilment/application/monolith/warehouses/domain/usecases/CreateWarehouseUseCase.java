package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.common.exception.BusinessRuleException;
import com.fulfilment.application.monolith.common.exception.ValidationException;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

/**
 * Use case for creating a new warehouse.
 * 
 * <p>
 * This use case implements all business rules and validations required for
 * warehouse creation as specified in the requirements:
 * </p>
 * 
 * <p>
 * <b>Business Rules Enforced:</b>
 * </p>
 * <ul>
 * <li><b>Business Unit Code Verification:</b> Ensures the business unit code
 * doesn't already exist</li>
 * <li><b>Location Validation:</b> Confirms the warehouse location is valid and
 * exists</li>
 * <li><b>Warehouse Creation Feasibility:</b> Checks if max warehouses limit has
 * been reached</li>
 * <li><b>Capacity Validation:</b> Ensures capacity doesn't exceed location
 * maximum</li>
 * <li><b>Stock Validation:</b> Validates stock doesn't exceed warehouse
 * capacity</li>
 * </ul>
 * 
 * <p>
 * <b>Example Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * Warehouse warehouse = new Warehouse();
 * warehouse.businessUnitCode = "WH-001";
 * warehouse.location = "AMSTERDAM-001";
 * warehouse.capacity = 50;
 * warehouse.stock = 30;
 * 
 * createWarehouseUseCase.create(warehouse);
 * }</pre>
 * 
 * <p>
 * <b>Design Pattern:</b> Use Case Pattern (Clean Architecture)
 * </p>
 * <p>
 * <b>Thread Safety:</b> Thread-safe (ApplicationScoped)
 * </p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private static final Logger LOGGER = Logger.getLogger(CreateWarehouseUseCase.class);

  private final WarehouseStore warehouseStore;
  private final WarehouseRepository warehouseRepository;
  private final LocationResolver locationResolver;

  /**
   * Constructs a new create warehouse use case.
   *
   * @param warehouseStore      the warehouse store for persistence operations
   * @param warehouseRepository the warehouse repository for queries
   * @param locationResolver    the location resolver service
   */
  @Inject
  public CreateWarehouseUseCase(WarehouseStore warehouseStore, WarehouseRepository warehouseRepository,
      LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.warehouseRepository = warehouseRepository;
    this.locationResolver = locationResolver;
  }

  /**
   * Creates a new warehouse after validating all business rules.
   * 
   * <p>
   * This method performs comprehensive validation before creating the warehouse.
   * If any validation fails, an appropriate exception is thrown.
   * </p>
   *
   * @param warehouse the warehouse to create
   * @throws ValidationException   if input validation fails
   * @throws BusinessRuleException if business rules are violated
   */
  @Override
  public void create(Warehouse warehouse) {
    LOGGER.infof("Creating warehouse with business unit code: %s", warehouse.businessUnitCode);

    // Input validation
    validateInput(warehouse);

    // Business rule 1: Business Unit Code Verification
    validateBusinessUnitCodeUniqueness(warehouse.businessUnitCode);

    // Business rule 2: Location Validation
    Location location = validateLocation(warehouse.location);

    // Business rule 3: Warehouse Creation Feasibility
    validateWarehouseLimit(warehouse.location, location);

    // Business rule 4: Capacity Validation
    validateCapacity(warehouse, location);

    // Business rule 5: Stock Validation
    validateStock(warehouse);

    // Set creation timestamp
    warehouse.createdAt = LocalDateTime.now();

    // Create the warehouse
    warehouseStore.create(warehouse);

    LOGGER.infof("Successfully created warehouse: %s at location: %s",
        warehouse.businessUnitCode, warehouse.location);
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
   * Validates that the business unit code is unique.
   *
   * @param businessUnitCode the business unit code to check
   * @throws BusinessRuleException if the code already exists
   */
  private void validateBusinessUnitCodeUniqueness(String businessUnitCode) {
    Warehouse existing = warehouseRepository.findActiveByBusinessUnitCode(businessUnitCode);
    if (existing != null) {
      throw new BusinessRuleException(
          "Business unit code already exists: " + businessUnitCode,
          "DUPLICATE_BUSINESS_UNIT_CODE");
    }
  }

  /**
   * Validates that the location exists.
   *
   * @param locationId the location identifier
   * @return the validated location
   * @throws BusinessRuleException if location doesn't exist
   */
  private Location validateLocation(String locationId) {
    Location location = locationResolver.resolveByIdentifier(locationId);
    if (location == null) {
      throw new BusinessRuleException(
          "Invalid location: " + locationId + ". Location does not exist.",
          "INVALID_LOCATION");
    }
    return location;
  }

  /**
   * Validates that the maximum number of warehouses hasn't been reached.
   *
   * @param locationId the location identifier
   * @param location   the location object
   * @throws BusinessRuleException if max warehouses limit reached
   */
  private void validateWarehouseLimit(String locationId, Location location) {
    long currentCount = warehouseRepository.countActiveWarehousesAtLocation(locationId);
    if (currentCount >= location.maxNumberOfWarehouses) {
      throw new BusinessRuleException(
          String.format("Maximum number of warehouses (%d) already reached at location: %s",
              location.maxNumberOfWarehouses, locationId),
          "MAX_WAREHOUSES_REACHED");
    }
  }

  /**
   * Validates warehouse capacity against location limits.
   *
   * @param warehouse the warehouse being created
   * @param location  the location object
   * @throws BusinessRuleException if capacity exceeds limits
   */
  private void validateCapacity(Warehouse warehouse, Location location) {
    int currentTotalCapacity = warehouseRepository.getTotalCapacityAtLocation(warehouse.location);
    int newTotalCapacity = currentTotalCapacity + warehouse.capacity;

    if (newTotalCapacity > location.maxCapacity) {
      throw new BusinessRuleException(
          String.format("Total capacity (%d) would exceed location maximum (%d). Current: %d, Adding: %d",
              newTotalCapacity, location.maxCapacity, currentTotalCapacity, warehouse.capacity),
          "CAPACITY_EXCEEDED");
    }
  }

  /**
   * Validates that stock doesn't exceed warehouse capacity.
   *
   * @param warehouse the warehouse to validate
   * @throws BusinessRuleException if stock exceeds capacity
   */
  private void validateStock(Warehouse warehouse) {
    if (warehouse.stock > warehouse.capacity) {
      throw new BusinessRuleException(
          String.format("Stock (%d) cannot exceed warehouse capacity (%d)",
              warehouse.stock, warehouse.capacity),
          "STOCK_EXCEEDS_CAPACITY");
    }
  }
}
