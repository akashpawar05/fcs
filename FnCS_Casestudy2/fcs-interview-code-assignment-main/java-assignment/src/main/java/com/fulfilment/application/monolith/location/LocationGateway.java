package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Gateway for resolving location information in the warehouse management
 * system.
 * 
 * <p>
 * This class provides access to predefined location data, which includes
 * information
 * about geographical places where warehouses can be established. Each location
 * has
 * constraints on the maximum number of warehouses and total capacity allowed.
 * </p>
 * 
 * <p>
 * <b>Available Locations:</b>
 * </p>
 * <ul>
 * <li>ZWOLLE-001: Max 1 warehouse, Max capacity 40</li>
 * <li>ZWOLLE-002: Max 2 warehouses, Max capacity 50</li>
 * <li>AMSTERDAM-001: Max 5 warehouses, Max capacity 100</li>
 * <li>AMSTERDAM-002: Max 3 warehouses, Max capacity 75</li>
 * <li>TILBURG-001: Max 1 warehouse, Max capacity 40</li>
 * <li>HELMOND-001: Max 1 warehouse, Max capacity 45</li>
 * <li>EINDHOVEN-001: Max 2 warehouses, Max capacity 70</li>
 * <li>VETSBY-001: Max 1 warehouse, Max capacity 90</li>
 * </ul>
 * 
 * <p>
 * <b>Design Pattern:</b> Gateway Pattern - Provides a simplified interface to
 * location data
 * </p>
 * <p>
 * <b>Thread Safety:</b> Thread-safe (immutable static data)
 * </p>
 * 
 * @author Warehouse Management System
 * @version 1.0
 * @since 2026-01-23
 * @see Location
 * @see LocationResolver
 */
@ApplicationScoped
public class LocationGateway implements LocationResolver {

  private static final List<Location> locations = new ArrayList<>();

  static {
    locations.add(new Location("ZWOLLE-001", 1, 40));
    locations.add(new Location("ZWOLLE-002", 2, 50));
    locations.add(new Location("AMSTERDAM-001", 5, 100));
    locations.add(new Location("AMSTERDAM-002", 3, 75));
    locations.add(new Location("TILBURG-001", 1, 40));
    locations.add(new Location("HELMOND-001", 1, 45));
    locations.add(new Location("EINDHOVEN-001", 2, 70));
    locations.add(new Location("VETSBY-001", 1, 90));
  }

  /**
   * Resolves a location by its unique identifier.
   * 
   * <p>
   * This method searches through the predefined list of locations and returns
   * the location matching the specified identifier. The search is case-sensitive.
   * </p>
   * 
   * <p>
   * <b>Implementation Note:</b> Uses Java Stream API for efficient searching.
   * Time Complexity: O(n) where n is the number of locations.
   * </p>
   * 
   * <p>
   * <b>Example Usage:</b>
   * </p>
   * 
   * <pre>{@code
   * Location location = locationGateway.resolveByIdentifier("AMSTERDAM-001");
   * if (location != null) {
   *   System.out.println("Found location with max capacity: " + location.maxCapacity);
   * }
   * }</pre>
   *
   * @param identifier the unique identifier of the location (e.g.,
   *                   "AMSTERDAM-001")
   * @return the Location object if found, null otherwise
   * @throws NullPointerException if identifier is null
   */
  @Override
  public Location resolveByIdentifier(String identifier) {
    if (identifier == null) {
      throw new NullPointerException("Location identifier cannot be null");
    }

    return locations.stream()
        .filter(location -> identifier.equals(location.identification))
        .findFirst()
        .orElse(null);
  }
}
