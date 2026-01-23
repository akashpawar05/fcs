package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.common.exception.ResourceNotFoundException;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ArchiveWarehouseUseCaseTest {

    @Mock
    WarehouseStore warehouseStore;

    @Mock
    WarehouseRepository warehouseRepository;

    ArchiveWarehouseUseCase archiveWarehouseUseCase;

    @BeforeEach
    public void setup() {
        archiveWarehouseUseCase = new ArchiveWarehouseUseCase(warehouseStore, warehouseRepository);
    }

    @Test
    public void archive_ExistingWarehouse_Success() {
        // Arrange
        String buCode = "WH-001";
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = buCode;

        Warehouse existingWarehouse = new Warehouse();
        existingWarehouse.businessUnitCode = buCode;

        when(warehouseRepository.findActiveByBusinessUnitCode(buCode)).thenReturn(existingWarehouse);

        // Act
        archiveWarehouseUseCase.archive(warehouse);

        // Assert
        verify(warehouseStore).update(existingWarehouse);
        assertNotNull(existingWarehouse.archivedAt);
    }

    @Test
    public void archive_NonExistingWarehouse_ThrowsException() {
        // Arrange
        String buCode = "WH-UNKNOWN";
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = buCode;

        when(warehouseRepository.findActiveByBusinessUnitCode(buCode)).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            archiveWarehouseUseCase.archive(warehouse);
        });
    }

    @Test
    public void archive_NullInput_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> archiveWarehouseUseCase.archive(null));
    }
}
