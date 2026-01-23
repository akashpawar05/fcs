package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.greaterThan;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

@QuarkusTest
public class StoreResourceTest {

    @Test
    @DisplayName("Should create store successfully")
    public void testCreateStore() {
        Store store = new Store();
        store.name = "Test Store";
        store.quantityProductsInStock = 100;

        given()
                .contentType(ContentType.JSON)
                .body(store)
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", is("Test Store"))
                .body("quantityProductsInStock", is(100));
    }

    @Test
    @DisplayName("Should list all stores")
    public void testListAllStores() {
        given()
                .when()
                .get("/store")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    @DisplayName("Should get store by ID")
    public void testGetStoreById() {
        // First create a store
        Store store = new Store();
        store.name = "Store for Get Test";
        store.quantityProductsInStock = 50;

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body(store)
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then retrieve it
        given()
                .when()
                .get("/store/" + storeId)
                .then()
                .statusCode(200)
                .body("id", is(storeId))
                .body("name", is("Store for Get Test"));
    }

    @Test
    @DisplayName("Should return 404 for non-existent store")
    public void testGetNonExistentStore() {
        given()
                .when()
                .get("/store/999999")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should update store successfully")
    public void testUpdateStore() {
        // First create a store
        Store store = new Store();
        store.name = "Store to Update";
        store.quantityProductsInStock = 75;

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body(store)
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then update it
        Store updatedStore = new Store();
        updatedStore.name = "Updated Store Name";
        updatedStore.quantityProductsInStock = 150;

        given()
                .contentType(ContentType.JSON)
                .body(updatedStore)
                .when()
                .put("/store/" + storeId)
                .then()
                .statusCode(200)
                .body("name", is("Updated Store Name"))
                .body("quantityProductsInStock", is(150));
    }

    @Test
    @DisplayName("Should fail to update store without name")
    public void testUpdateStoreWithoutName() {
        // First create a store
        Store store = new Store();
        store.name = "Store for Validation Test";
        store.quantityProductsInStock = 50;

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body(store)
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Try to update without name
        Store updatedStore = new Store();
        updatedStore.name = null;
        updatedStore.quantityProductsInStock = 100;

        given()
                .contentType(ContentType.JSON)
                .body(updatedStore)
                .when()
                .put("/store/" + storeId)
                .then()
                .statusCode(422);
    }

    @Test
    @DisplayName("Should delete store successfully")
    public void testDeleteStore() {
        // First create a store
        Store store = new Store();
        store.name = "Store to Delete";
        store.quantityProductsInStock = 25;

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body(store)
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Then delete it
        given()
                .when()
                .delete("/store/" + storeId)
                .then()
                .statusCode(204);

        // Verify it's deleted
        given()
                .when()
                .get("/store/" + storeId)
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should fail to create store with ID set")
    public void testCreateStoreWithIdSet() {
        Store store = new Store();
        store.id = 12345L;
        store.name = "Invalid Store";
        store.quantityProductsInStock = 50;

        given()
                .contentType(ContentType.JSON)
                .body(store)
                .when()
                .post("/store")
                .then()
                .statusCode(422);
    }
}
