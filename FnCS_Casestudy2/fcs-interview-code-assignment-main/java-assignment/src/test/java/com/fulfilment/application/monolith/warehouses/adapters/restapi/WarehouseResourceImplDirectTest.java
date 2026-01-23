package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.common.exception.ResourceNotFoundException;
import com.warehouse.api.beans.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class WarehouseResourceImplDirectTest {

    @Inject
    WarehouseResourceImpl warehouseResource;

    @Test
    @Transactional
    @DisplayName("Should list all warehouses")
    public void testListAllWarehouses() {
        var warehouses = warehouseResource.listAllWarehousesUnits();
        assertNotNull(warehouses);
    }

    @Test
    @Transactional
    @DisplayName("Should create warehouse successfully")
    public void testCreateWarehouse() {
        String uniqueCode = "DIRECT-TEST-" + System.currentTimeMillis();

        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("ZWOLLE-002");
        warehouse.setCapacity(30);
        warehouse.setStock(15);

        Warehouse created = warehouseResource.createANewWarehouseUnit(warehouse);
        assertNotNull(created);
        assertEquals(uniqueCode, created.getBusinessUnitCode());
        assertEquals("ZWOLLE-002", created.getLocation());
    }

    @Test
    @Transactional
    @DisplayName("Should get warehouse by business unit code")
    public void testGetWarehouseByCode() {
        // Create a warehouse first
        String uniqueCode = "DIRECT-GET-" + System.currentTimeMillis();

        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("AMSTERDAM-002");
        warehouse.setCapacity(40);
        warehouse.setStock(20);

        warehouseResource.createANewWarehouseUnit(warehouse);

        // Retrieve it
        Warehouse found = warehouseResource.getAWarehouseUnitByID(uniqueCode);
        assertNotNull(found);
        assertEquals(uniqueCode, found.getBusinessUnitCode());
    }

    @Test
    @Transactional
    @DisplayName("Should throw exception for non-existent warehouse")
    public void testGetNonExistentWarehouse() {
        assertThrows(ResourceNotFoundException.class, () -> {
            warehouseResource.getAWarehouseUnitByID("NON-EXISTENT-CODE-" + System.currentTimeMillis());
        });
    }

    @Test
    @Transactional
    @DisplayName("Should archive warehouse successfully")
    public void testArchiveWarehouse() {
        // Create a warehouse
        String uniqueCode = "DIRECT-ARCHIVE-" + System.currentTimeMillis();

        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("EINDHOVEN-001");
        warehouse.setCapacity(35);
        warehouse.setStock(18);

        warehouseResource.createANewWarehouseUnit(warehouse);

        // Archive it - this should succeed
        warehouseResource.archiveAWarehouseUnitByID(uniqueCode);
    }

    @Test
    @Transactional
    @DisplayName("Should replace warehouse successfully")
    public void testReplaceWarehouse() {
        // Create a warehouse
        String uniqueCode = "DIRECT-REPLACE-" + System.currentTimeMillis();

        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("EINDHOVEN-001"); // Max 2 warehouses
        warehouse.setCapacity(40);
        warehouse.setStock(25);

        warehouseResource.createANewWarehouseUnit(warehouse);

        // Replace it
        Warehouse replacement = new Warehouse();
        replacement.setLocation("EINDHOVEN-001");
        replacement.setCapacity(60);
        replacement.setStock(25);

        Warehouse replaced = warehouseResource.replaceTheCurrentActiveWarehouse(uniqueCode, replacement);
        assertNotNull(replaced);
        assertEquals(uniqueCode, replaced.getBusinessUnitCode());
        assertEquals(60, replaced.getCapacity());
    }

    @Test
    @Transactional
    @DisplayName("Should throw exception when replacing non-existent warehouse")
    public void testReplaceNonExistentWarehouse() {
        Warehouse replacement = new Warehouse();
        replacement.setLocation("AMSTERDAM-001");
        replacement.setCapacity(50);
        replacement.setStock(20);

        assertThrows(ResourceNotFoundException.class, () -> {
            warehouseResource.replaceTheCurrentActiveWarehouse("NON-EXISTENT-" + System.currentTimeMillis(),
                    replacement);
        });
    }
}
