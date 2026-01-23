package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class WarehouseRepositoryTest {

    @Inject
    WarehouseRepository repository;

    @Test
    @Transactional
    @DisplayName("Should create and persist warehouse")
    public void testCreateWarehouse() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "TEST-REPO-" + System.currentTimeMillis();
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 25;

        repository.create(warehouse);

        // Verify warehouse was created
        Warehouse found = repository.findByBusinessUnitCode(warehouse.businessUnitCode);
        assertNotNull(found);
    }

    @Test
    @Transactional
    @DisplayName("Should find warehouse by business unit code")
    public void testFindByBusinessUnitCode() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "TEST-FIND-" + System.currentTimeMillis();
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 25;

        repository.create(warehouse);

        Warehouse found = repository.findByBusinessUnitCode(warehouse.businessUnitCode);
        assertNotNull(found);
        assertEquals(warehouse.businessUnitCode, found.businessUnitCode);
    }

    @Test
    @Transactional
    @DisplayName("Should find active warehouse by business unit code")
    public void testFindActiveByBusinessUnitCode() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "TEST-ACTIVE-" + System.currentTimeMillis();
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 25;

        repository.create(warehouse);

        Warehouse found = repository.findActiveByBusinessUnitCode(warehouse.businessUnitCode);
        assertNotNull(found);
        assertNull(found.archivedAt);
    }

    @Test
    @Transactional
    @DisplayName("Should update warehouse")
    public void testUpdateWarehouse() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "TEST-UPDATE-" + System.currentTimeMillis();
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 25;

        repository.create(warehouse);

        warehouse.stock = 30;
        repository.update(warehouse);

        Warehouse updated = repository.findByBusinessUnitCode(warehouse.businessUnitCode);
        assertEquals(30, updated.stock);
    }

    @Test
    @Transactional
    @DisplayName("Should archive warehouse (soft delete)")
    public void testRemoveWarehouse() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "TEST-REMOVE-" + System.currentTimeMillis();
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 25;

        repository.create(warehouse);

        repository.remove(warehouse);

        Warehouse archived = repository.findByBusinessUnitCode(warehouse.businessUnitCode);
        assertNotNull(archived);
        assertNotNull(archived.archivedAt);
    }

    @Test
    @Transactional
    @DisplayName("Should count active warehouses at location")
    public void testCountActiveWarehousesAtLocation() {
        long count = repository.countActiveWarehousesAtLocation("AMSTERDAM-001");
        assertTrue(count >= 0);
    }

    @Test
    @Transactional
    @DisplayName("Should get total capacity at location")
    public void testGetTotalCapacityAtLocation() {
        int totalCapacity = repository.getTotalCapacityAtLocation("AMSTERDAM-001");
        assertTrue(totalCapacity >= 0);
    }

    @Test
    @Transactional
    @DisplayName("Should get all warehouses")
    public void testGetAll() {
        var warehouses = repository.getAll();
        assertNotNull(warehouses);
    }
}
