package com.fulfilment.application.monolith.location;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.BeforeEach;

public class LocationGatewayTest {

  private LocationGateway locationGateway;

  @BeforeEach
  public void setup() {
    locationGateway = new LocationGateway();
  }

  @Test
  public void testResolveByIdentifier_ValidIdentifier() {
    // Arrange
    String validId = "AMSTERDAM-001";

    // Act
    Location location = locationGateway.resolveByIdentifier(validId);

    // Assert
    assertNotNull(location, "Location should not be null for valid identifier");
    assertEquals(validId, location.identification);
    assertEquals(5, location.maxNumberOfWarehouses);
  }

  @Test
  public void testResolveByIdentifier_UnknownIdentifier() {
    // Arrange
    String invalidId = "UNKNOWN-999";

    // Act
    Location location = locationGateway.resolveByIdentifier(invalidId);

    // Assert
    assertNull(location, "Location should be null for unknown identifier");
  }

  @Test
  public void testResolveByIdentifier_NullIdentifier() {
    // Act & Assert
    assertThrows(NullPointerException.class, () -> {
      locationGateway.resolveByIdentifier(null);
    }, "Should throw NullPointerException for null identifier");
  }
}
