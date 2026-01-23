# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Yes, I would definitely refactor this codebase for consistency. Currently, we observe three distinct patterns:
1. Active Record (PanacheEntity) in `Store` - entities manage their own persistence.
2. Repository Pattern (PanacheRepository) in `Product` - separate repository classes.
3. Clean/Hexagonal Architecture in `Warehouse` - use cases, ports, and adapters.

**Why Refactor?**
Having multiple patterns for the same responsibility (DB access) confuses new developers and makes global changes (e.g., adding auditing or caching) difficult.

**My Approach:**
I would standardize on **Clean Architecture (Hexagonal)** for the core business domain (Warehouses, and potentially complex Store logic) and the **Repository Pattern** for simple CRUD lookups (Products).
- **Avoid Active Record** in this context: While convenient for prototypes, it tightly couples the database schema to the domain model, making it harder to test domain logic in isolation and harder to change the DB structure without affecting business rules.
- Decouples the domain from the persistence technology (Hibernate/Panache). It allows us to easily mock the storage layer during unit testing of business logic, ensuring our core rules are tested fast and without DB dependencies.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
**Contract-First :**
*   **Pros:**
    *   Single Source of Truth: Frontend and Backend teams can work in parallel based on this agreement.
    *   Catch breaking changes before code is written.
    *   Automation: Clients and Server stubs can be auto-generated, reducing boilerplate and sync errors.
*   **Cons:**
    *   Requires tooling setup.
    *   "Generated code" can be frustrating if the generator has bugs.

**Code-First :**
*   **Pros:**
    *   Fastest for solo developers or initial prototyping.
    *   Complete control over the code structure immediately.
*   **Cons:**
    *   Documentation (Swagger UI) often lags behind code.
    *   Frontend teams are blocked until the backend implementation is ready or mocked manually.

**My Choice:**
For a professional, long-lived "Warehouse Management System", I would choose **Contract-First (OpenAPI)**. The initial investment pays off in team velocity and stability.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt

1.  **Unit Tests:**
    *   **Focus:** Use cases, domain entities, and business rules (e.g., Warehouse capacity logic).
    *   Test the core value of the software. They should make up ~70% of the suite.
    *   **Implementation:** standard JUnit 5 + Mockito. No Spring/Quarkus context loading.

2.  **Integration Tests:**
    *   **Focus:** REST endpoints, Database Repository.
    *   **Why:** To verify that our "end-to-end" works—that the JSON deserializes correctly and the SQL queries are valid.
    *   **Implementation:** ` TestContainers (PostgreSQL). This ensures we test against a real DB.

3.  **End-to-End:**
    *   **Focus:** Critical user journeys (e.g., "Create Warehouse -> Add Stock").
    *   **Why:** To ensure the system works as a whole. kept to a minimum due to maintenance costs.

**Ensuring Effective Coverage:**
*   **CI Gates:** Enforce coverage thresholds (e.g., 80%) in the build pipeline (`mvn verify`), as we have configured with JaCoCo. Fails the build if coverage drops.
*   **Mutation Testing:** Occasionally run mutation testing 
*   **Review:** Treat test code as production code during code reviews.
```
