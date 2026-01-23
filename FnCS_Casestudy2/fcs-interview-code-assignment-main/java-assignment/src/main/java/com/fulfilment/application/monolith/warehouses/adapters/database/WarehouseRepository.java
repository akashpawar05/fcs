package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for managing Warehouse entities in the database.
 * 
 * <p>
 * This repository implements the {@link WarehouseStore} port and provides
 * database persistence operations for warehouses using Panache ORM.
 * </p>
 * 
 * <p>
 * <b>Key Features:</b>
 * </p>
 * <ul>
 * <li>CRUD operations for warehouses</li>
 * <li>Soft delete (archiving) support</li>
 * <li>Business unit code-based queries</li>
 * <li>Automatic timestamp management</li>
 * </ul>
 * 
 * <p>
 * <b>Design Pattern:</b> Repository Pattern with Panache Active Record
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
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  /**
   * Retrieves all warehouses from the database.
   * 
   * <p>
   * This method returns both active and archived warehouses.
   * Use filtering on the archivedAt field to get only active warehouses.
   * </p>
   *
   * @return list of all warehouses
   */
  @Override
  public List<Warehouse> getAll() {
    return this.listAll().stream().map(DbWarehouse::toWarehouse).toList();
  }

  /**
   * Creates a new warehouse in the database.
   * 
   * <p>
   * This method converts the domain model to a database entity,
   * sets the creation timestamp, and persists it to the database.
   * </p>
   * 
   * <p>
   * <b>Transaction:</b> Must be called within a transactional context
   * </p>
   *
   * @param warehouse the warehouse domain model to create
   * @throws NullPointerException if warehouse is null
   */
  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    if (warehouse == null) {
      throw new NullPointerException("Warehouse cannot be null");
    }

    DbWarehouse dbWarehouse = new DbWarehouse();
    dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt = warehouse.createdAt != null ? warehouse.createdAt : LocalDateTime.now();
    dbWarehouse.archivedAt = warehouse.archivedAt;

    persist(dbWarehouse);
  }

  /**
   * Updates an existing warehouse in the database.
   * 
   * <p>
   * This method finds the warehouse by business unit code and updates its fields.
   * If the warehouse is not found, an exception is thrown.
   * </p>
   * 
   * <p>
   * <b>Transaction:</b> Must be called within a transactional context
   * </p>
   *
   * @param warehouse the warehouse domain model with updated data
   * @throws IllegalArgumentException if warehouse with the business unit code is
   *                                  not found
   */
  @Override
  @Transactional
  public void update(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null) {
      throw new IllegalArgumentException("Warehouse and business unit code cannot be null");
    }

    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode).firstResult();

    if (dbWarehouse == null) {
      throw new IllegalArgumentException("Warehouse not found with business unit code: " + warehouse.businessUnitCode);
    }

    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.archivedAt = warehouse.archivedAt;

    persist(dbWarehouse);
  }

  /**
   * Soft deletes (archives) a warehouse.
   * 
   * <p>
   * This method sets the archivedAt timestamp instead of physically deleting the
   * record.
   * This preserves historical data and allows for audit trails.
   * </p>
   * 
   * <p>
   * <b>Transaction:</b> Must be called within a transactional context
   * </p>
   *
   * @param warehouse the warehouse to archive
   * @throws IllegalArgumentException if warehouse with the business unit code is
   *                                  not found
   */
  @Override
  @Transactional
  public void remove(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null) {
      throw new IllegalArgumentException("Warehouse and business unit code cannot be null");
    }

    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode).firstResult();

    if (dbWarehouse == null) {
      throw new IllegalArgumentException("Warehouse not found with business unit code: " + warehouse.businessUnitCode);
    }

    dbWarehouse.archivedAt = LocalDateTime.now();
    persist(dbWarehouse);
  }

  /**
   * Finds a warehouse by its business unit code.
   * 
   * <p>
   * This method searches for both active and archived warehouses.
   * The business unit code is unique across all warehouses (including archived
   * ones).
   * </p>
   *
   * @param buCode the business unit code to search for
   * @return the warehouse if found, null otherwise
   */
  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    if (buCode == null) {
      return null;
    }

    DbWarehouse dbWarehouse = find("businessUnitCode", buCode).firstResult();
    return dbWarehouse != null ? dbWarehouse.toWarehouse() : null;
  }

  /**
   * Finds the active (non-archived) warehouse by business unit code.
   * 
   * <p>
   * This is a helper method to find only active warehouses,
   * excluding those that have been archived.
   * </p>
   *
   * @param buCode the business unit code to search for
   * @return the active warehouse if found, null otherwise
   */
  public Warehouse findActiveByBusinessUnitCode(String buCode) {
    if (buCode == null) {
      return null;
    }

    DbWarehouse dbWarehouse = find("businessUnitCode = ?1 and archivedAt is null", buCode).firstResult();
    return dbWarehouse != null ? dbWarehouse.toWarehouse() : null;
  }

  /**
   * Counts the number of active warehouses at a specific location.
   * 
   * <p>
   * This method is used to enforce the maximum warehouse limit per location.
   * </p>
   *
   * @param locationId the location identifier
   * @return the count of active warehouses at the location
   */
  public long countActiveWarehousesAtLocation(String locationId) {
    return count("location = ?1 and archivedAt is null", locationId);
  }

  /**
   * Gets the total capacity of all active warehouses at a specific location.
   * 
   * <p>
   * This method is used to enforce the maximum capacity limit per location.
   * </p>
   *
   * @param locationId the location identifier
   * @return the sum of capacities of all active warehouses at the location
   */
  public int getTotalCapacityAtLocation(String locationId) {
    List<DbWarehouse> warehouses = list("location = ?1 and archivedAt is null", locationId);
    return warehouses.stream()
        .mapToInt(w -> w.capacity != null ? w.capacity : 0)
        .sum();
  }
}
