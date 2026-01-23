package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.common.exception.BusinessRuleException;
import com.fulfilment.application.monolith.common.exception.ValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CreateWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    WarehouseRepository warehouseRepository;

    @Mock
    LocationResolver locationResolver;

    CreateWarehouseUseCase createWarehouseUseCase;

    @BeforeEach
    public void setup() {
        createWarehouseUseCase = new CreateWarehouseUseCase(warehouseStore, warehouseRepository, locationResolver);
    }

    @Test
    public void create_ValidWarehouse_Success() {
        // Arrange
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 10;

        Location location = new Location("AMSTERDAM-001", 5, 100);

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(location);
        when(warehouseRepository.countActiveWarehousesAtLocation("AMSTERDAM-001")).thenReturn(0L);
        when(warehouseRepository.getTotalCapacityAtLocation("AMSTERDAM-001")).thenReturn(0);

        // Act
        createWarehouseUseCase.create(warehouse);

        // Assert
        verify(warehouseStore).create(warehouse);
        assertNotNull(warehouse.createdAt);
    }

    @Test
    public void create_DuplicateBusinessUnitCode_ThrowsException() {
        // Arrange
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 10;

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(new Warehouse());

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            createWarehouseUseCase.create(warehouse);
        });

        assertEquals("DUPLICATE_BUSINESS_UNIT_CODE", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void create_InvalidLocation_ThrowsException() {
        // Arrange
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "INVALID-LOC";
        warehouse.capacity = 50;
        warehouse.stock = 10;

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("INVALID-LOC")).thenReturn(null);

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            createWarehouseUseCase.create(warehouse);
        });

        assertEquals("INVALID_LOCATION", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void create_MaxWarehousesReached_ThrowsException() {
        // Arrange
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 10;

        Location location = new Location("AMSTERDAM-001", 2, 100);

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(location);
        when(warehouseRepository.countActiveWarehousesAtLocation("AMSTERDAM-001")).thenReturn(2L); // Limit reached

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            createWarehouseUseCase.create(warehouse);
        });

        assertEquals("MAX_WAREHOUSES_REACHED", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void create_CapacityExceeded_ThrowsException() {
        // Arrange
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 60; // Requesting 60
        warehouse.stock = 10;

        Location location = new Location("AMSTERDAM-001", 5, 100);

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(location);
        when(warehouseRepository.countActiveWarehousesAtLocation("AMSTERDAM-001")).thenReturn(1L);
        when(warehouseRepository.getTotalCapacityAtLocation("AMSTERDAM-001")).thenReturn(50); // Already has 50. 50+60 =
                                                                                              // 110 >
        // 100

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            createWarehouseUseCase.create(warehouse);
        });

        assertEquals("CAPACITY_EXCEEDED", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void create_StockExceedsCapacity_ThrowsException() {
        // Arrange
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH-001";
        warehouse.location = "AMSTERDAM-001";
        warehouse.capacity = 50;
        warehouse.stock = 60; // Stock > Capacity

        Location location = new Location("AMSTERDAM-001", 5, 100);

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("AMSTERDAM-001")).thenReturn(location);
        when(warehouseRepository.countActiveWarehousesAtLocation("AMSTERDAM-001")).thenReturn(0L);
        when(warehouseRepository.getTotalCapacityAtLocation("AMSTERDAM-001")).thenReturn(0);

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            createWarehouseUseCase.create(warehouse);
        });

        assertEquals("STOCK_EXCEEDS_CAPACITY", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void create_NullBusinessUnitCode_ThrowsValidationException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = null;

        assertThrows(ValidationException.class, () -> createWarehouseUseCase.create(warehouse));
    }
}
