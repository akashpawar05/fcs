package com.fulfilment.application.monolith.warehouses.domain.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class WarehouseTest {

    @Test
    @DisplayName("Should create warehouse with all fields")
    public void testWarehouseCreation() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 100;
        warehouse.stock = 50;
        warehouse.createdAt = LocalDateTime.now();

        assertEquals("WH-001", warehouse.businessUnitCode);
        assertEquals("AMSTERDAM-001", warehouse.location);
        assertEquals(100, warehouse.capacity);
        assertEquals(50, warehouse.stock);
        assertNotNull(warehouse.createdAt);
    }

    @Test
    @DisplayName("Should allow null values")
    public void testWarehouseWithNulls() {
        Warehouse warehouse = new Warehouse();
        assertNull(warehouse.businessUnitCode);
        assertNull(warehouse.location);
        assertNull(warehouse.capacity);
        assertNull(warehouse.stock);
        assertNull(warehouse.createdAt);
        assertNull(warehouse.archivedAt);
    }

    @Test
    @DisplayName("Should set archived timestamp")
    public void testWarehouseArchive() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-ARCHIVE";
        warehouse.archivedAt = LocalDateTime.now();

        assertNotNull(warehouse.archivedAt);
    }
}
