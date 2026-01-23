package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.common.exception.ResourceNotFoundException;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

/**
 * Use case for archiving a warehouse.
 * 
 * <p>
 * This use case implements soft deletion of warehouses by setting the
 * archivedAt
 * timestamp. Archived warehouses are preserved in the database for historical
 * tracking
 * and audit purposes but are excluded from active operations.
 * </p>
 * 
 * <p>
 * <b>Archive Process:</b>
 * </p>
 * <ol>
 * <li>Find the warehouse by business unit code</li>
 * <li>Verify the warehouse exists and is active</li>
 * <li>Set the archivedAt timestamp to current time</li>
 * <li>Update the warehouse in the database</li>
 * </ol>
 * 
 * <p>
 * <b>Benefits of Soft Delete:</b>
 * </p>
 * <ul>
 * <li>Preserves historical data for reporting and analysis</li>
 * <li>Maintains audit trail for compliance</li>
 * <li>Allows for potential restoration if needed</li>
 * <li>Supports business unit code reuse in replacement scenarios</li>
 * </ul>
 * 
 * <p>
 * <b>Example Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * Warehouse warehouse = new Warehouse();
 * warehouse.businessUnitCode = "WH-001";
 * 
 * archiveWarehouseUseCase.archive(warehouse);
 * }</pre>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 */
@ApplicationScoped
public class ArchiveWarehouseUseCase implements ArchiveWarehouseOperation {

  private static final Logger LOGGER = Logger.getLogger(ArchiveWarehouseUseCase.class);

  private final WarehouseStore warehouseStore;
  private final WarehouseRepository warehouseRepository;

  /**
   * Constructs a new archive warehouse use case.
   *
   * @param warehouseStore      the warehouse store for persistence operations
   * @param warehouseRepository the warehouse repository for queries
   */
  @Inject
  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore, WarehouseRepository warehouseRepository) {
    this.warehouseStore = warehouseStore;
    this.warehouseRepository = warehouseRepository;
  }

  /**
   * Archives a warehouse by setting its archivedAt timestamp.
   * 
   * <p>
   * This method performs a soft delete, preserving the warehouse data
   * for historical purposes while marking it as inactive.
   * </p>
   *
   * @param warehouse the warehouse to archive (must have businessUnitCode set)
   * @throws ResourceNotFoundException if warehouse doesn't exist or is already
   *                                   archived
   * @throws IllegalArgumentException  if business unit code is null
   */
  @Override
  public void archive(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null) {
      throw new IllegalArgumentException("Warehouse and business unit code cannot be null");
    }

    LOGGER.infof("Archiving warehouse with business unit code: %s", warehouse.businessUnitCode);

    // Find the existing active warehouse
    Warehouse existingWarehouse = warehouseRepository.findActiveByBusinessUnitCode(warehouse.businessUnitCode);

    if (existingWarehouse == null) {
      throw new ResourceNotFoundException(
          "Warehouse",
          "businessUnitCode",
          warehouse.businessUnitCode);
    }

    // Set archive timestamp
    existingWarehouse.archivedAt = LocalDateTime.now();

    // Update the warehouse
    warehouseStore.update(existingWarehouse);

    LOGGER.infof("Successfully archived warehouse: %s", warehouse.businessUnitCode);
  }
}
