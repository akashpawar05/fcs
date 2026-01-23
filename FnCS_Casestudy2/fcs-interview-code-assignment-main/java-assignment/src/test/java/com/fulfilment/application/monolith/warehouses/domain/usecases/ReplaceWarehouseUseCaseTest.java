package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import com.fulfilment.application.monolith.common.exception.BusinessRuleException;
import com.fulfilment.application.monolith.common.exception.ResourceNotFoundException;
import com.fulfilment.application.monolith.common.exception.ValidationException;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ReplaceWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    WarehouseRepository warehouseRepository;

    ReplaceWarehouseUseCase replaceWarehouseUseCase;

    @BeforeEach
    public void setup() {
        replaceWarehouseUseCase = new ReplaceWarehouseUseCase(warehouseStore, warehouseRepository);
    }

    @Test
    public void replace_ValidRequest_Success() {
        // Arrange
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "WH-001";
        oldWarehouse.stock = 40;
        oldWarehouse.capacity = 50;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "WH-001";
        newWarehouse.location = "AMSTERDAM-001";
        newWarehouse.capacity = 60; // Increased capacity
        newWarehouse.stock = 40; // Same stock

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(oldWarehouse);

        // Act
        replaceWarehouseUseCase.replace(newWarehouse);

        // Assert
        verify(warehouseStore).update(oldWarehouse); // Archive old
        verify(warehouseStore).create(newWarehouse); // Create new

        assertNotNull(oldWarehouse.archivedAt);
        assertNotNull(newWarehouse.createdAt);
        assertNull(newWarehouse.archivedAt);
    }

    @Test
    public void replace_CapacityTooLow_ThrowsException() {
        // Arrange
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "WH-001";
        oldWarehouse.stock = 40;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "WH-001";
        newWarehouse.location = "AMSTERDAM-001";
        newWarehouse.capacity = 30; // Capacity (30) < Old Stock (40)
        newWarehouse.stock = 40;

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(oldWarehouse);

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            replaceWarehouseUseCase.replace(newWarehouse);
        });

        assertEquals("INSUFFICIENT_CAPACITY", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void replace_StockMismatch_ThrowsException() {
        // Arrange
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "WH-001";
        oldWarehouse.stock = 40;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "WH-001";
        newWarehouse.location = "AMSTERDAM-001";
        newWarehouse.capacity = 60;
        newWarehouse.stock = 35; // Don't match old stock

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-001")).thenReturn(oldWarehouse);

        // Act & Assert
        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> {
            replaceWarehouseUseCase.replace(newWarehouse);
        });

        assertEquals("STOCK_MISMATCH", exception.getErrorCode());
        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void replace_WarehouseNotFound_ThrowsException() {
        // Arrange
        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "WH-UNKNOWN";
        newWarehouse.location = "AMSTERDAM-001";
        newWarehouse.capacity = 60;
        newWarehouse.stock = 40;

        when(warehouseRepository.findActiveByBusinessUnitCode("WH-UNKNOWN")).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            replaceWarehouseUseCase.replace(newWarehouse);
        });

        verify(warehouseStore, never()).create(any());
    }

    @Test
    public void replace_InvalidInput_ThrowsValidationException() {
        Warehouse invalidWarehouse = new Warehouse();
        // Missing fields

        assertThrows(ValidationException.class, () -> replaceWarehouseUseCase.replace(invalidWarehouse));
    }
}
