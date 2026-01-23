package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

@QuarkusTest
public class ProductResourceTest {

    @Test
    public void testCreateProduct() {
        Product product = new Product();
        product.name = "New-Product";
        product.description = "A generic product";
        product.price = BigDecimal.valueOf(19.99);
        product.stock = 50;

        given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/product")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", is("New-Product"));
    }
}
