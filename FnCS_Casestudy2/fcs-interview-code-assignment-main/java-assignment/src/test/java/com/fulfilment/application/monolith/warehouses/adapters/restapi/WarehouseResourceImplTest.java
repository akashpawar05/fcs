package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThan;

import com.warehouse.api.beans.Warehouse;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

@QuarkusTest
public class WarehouseResourceImplTest {

    @Test
    @DisplayName("Should create warehouse successfully with valid data")
    public void testCreateWarehouse() {
        String uniqueCode = "WH-TEST-" + System.currentTimeMillis();

        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("VETSBY-001");
        warehouse.setCapacity(20);
        warehouse.setStock(10);

        given()
                .contentType(ContentType.JSON)
                .body(warehouse)
                .when()
                .post("/warehouse")
                .then()
                .statusCode(200)
                .body("businessUnitCode", is(uniqueCode))
                .body("location", is("VETSBY-001"))
                .body("capacity", is(20))
                .body("stock", is(10));
    }

    @Test
    @DisplayName("Should list all warehouses")
    public void testListAllWarehouses() {
        given()
                .when()
                .get("/warehouse")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    @DisplayName("Should get warehouse by business unit code")
    public void testGetWarehouseByBusinessUnitCode() {
        String uniqueCode = "WH-GET-" + System.currentTimeMillis();
        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("HELMOND-001");
        warehouse.setCapacity(20);
        warehouse.setStock(10);

        given()
                .contentType(ContentType.JSON)
                .body(warehouse)
                .when()
                .post("/warehouse")
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/warehouse/" + uniqueCode)
                .then()
                .statusCode(200)
                .body("businessUnitCode", is(uniqueCode))
                .body("location", is("HELMOND-001"));
    }

    @Test
    @DisplayName("Should archive warehouse successfully")
    public void testArchiveWarehouse() {
        String uniqueCode = "WH-ARCHIVE-" + System.currentTimeMillis();
        Warehouse warehouse = new Warehouse();
        warehouse.setBusinessUnitCode(uniqueCode);
        warehouse.setLocation("AMSTERDAM-002");
        warehouse.setCapacity(20);
        warehouse.setStock(10);

        given()
                .contentType(ContentType.JSON)
                .body(warehouse)
                .when()
                .post("/warehouse")
                .then()
                .statusCode(200);

        given()
                .when()
                .delete("/warehouse/" + uniqueCode)
                .then()
                .statusCode(204);
    }
}
