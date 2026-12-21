# Independent Makers Marketplace (SST Lab 02)

Spring Boot REST API for managing independent maker shop profiles (`SellerProfile`) and their product listings (`Product`), persisted in MySQL using Spring Data JPA.

- **Base package**: `edu.sst.independentmakersmarketplace`
- **Entry point**: `IndependentMakersMarketplaceApplication`
- **Stack**: Java 25, Spring Boot 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`), MySQL Connector/J

---

## Setup & MySQL Database Instructions

### Prerequisites

- JDK 25 (`JAVA_HOME` configured)
- MySQL Server 8.0 running on `localhost:3306`
- Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on macOS/Linux)

### Create Database

```sql
CREATE DATABASE IF NOT EXISTS independent_makers_marketplace;
```

Hibernate (`spring.jpa.hibernate.ddl-auto=update`) automatically creates and updates the schema tables (`seller_profiles`, `seller_profile_categories`, `products`, `product_tags`).

### Environment Variables

Database credentials are never hardcoded in `application.properties`. Set `DB_PASSWORD` (and optionally `DB_USERNAME`, `DB_URL`) before running:

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `DB_PASSWORD` | Yes | — | MySQL user password |
| `DB_USERNAME` | No | `root` | MySQL username |
| `DB_URL` | No | `jdbc:mysql://localhost:3306/independent_makers_marketplace` | Application JDBC URL |

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your-mysql-password>"
```

### Build, Test & Run

Run from the `independent-makers-marketplace/` directory (where `pom.xml` resides):

```powershell
# Run context-loading test
.\mvnw.cmd test

# Build executable JAR
.\mvnw.cmd package

# Run the application on http://localhost:8080
.\mvnw.cmd spring-boot:run
```

---

## API Endpoints

A ready-to-import Postman v2.1 collection covering all 13 endpoints and validation/error cases is available at [`independent-makers-marketplace.postman_collection.json`](independent-makers-marketplace.postman_collection.json).

### Seller Profiles (`/api/profiles`)

| Method | Path | Controller Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201`, `400`, `409` |
| `GET` | `/api/profiles` | `findAll` | `200` |
| `GET` | `/api/profiles/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag={tag}` | `searchByTag` | `200`, `400` |

### Product Listings (`/api/listings`)

| Method | Path | Controller Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201`, `400`, `404` |
| `GET` | `/api/listings` | `findAll` | `200` |
| `GET` | `/api/listings/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/listings/{id}` | `replace` | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag={tag}` | `searchByTag` | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200`, `404` |

---

## Endpoint Examples

### 1. Create a Seller Profile (`POST /api/profiles`)

```bash
curl -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "shopName": "Clay Studio",
    "email": "clay@example.test",
    "shopDescription": "Makes ceramic kitchenware",
    "categories": ["ceramics"]
  }'
```

### 2. Create a Product Listing (`POST /api/listings`)

```bash
curl -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Glazed tea mug",
    "description": "Handmade blue stoneware mug",
    "tags": ["drinkware", "ceramics"],
    "ownerId": 1
  }'
```

### 3. Replace (`PUT`) vs Partial Update (`PATCH`)

```bash
# PUT supplies the full editable state (null optional fields clear values; missing/empty lists clear tags/categories)
curl -X PUT http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{
    "shopName": "Clay & Kiln Studio",
    "email": "clay@example.test",
    "shopDescription": null,
    "categories": ["ceramics", "tableware"]
  }'

# PATCH updates only supplied non-null fields and preserves the rest
curl -X PATCH http://localhost:8080/api/listings/1 \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Handmade blue stoneware mug - updated"
  }'
```

### 4. Search & Owner Lookup

```bash
# Case-insensitive complete-tag search (partial substrings like "ceram" return [])
curl "http://localhost:8080/api/profiles/search?tag=CERAMICS"
curl "http://localhost:8080/api/listings/search?tag=DRINKWARE"

# List products belonging to an existing owner (returns 404 if owner does not exist)
curl http://localhost:8080/api/listings/by-owner/1
```

---

## DTO Design Decisions & Error Handling

- **Separate Request & Response DTOs**: Dedicated plain Java classes (`SellerProfileCreateRequest`, `SellerProfileReplaceRequest`, `SellerProfilePatchRequest`, `SellerProfileResponse`, `ProductCreateRequest`, `ProductReplaceRequest`, `ProductPatchRequest`, `ProductResponse`) live in `edu.sst.independentmakersmarketplace.dto`.
- **Entity Isolation**: `SellerProfile` and `Product` JPA entities stay inside the persistence and service layers. Controllers accept request DTOs and return response DTOs mapped via `from(...)`.
- **Validation**: `CreateRequest` and `ReplaceRequest` DTOs use `@NotBlank`, `@NotNull`, and `@Email` with `@Valid` on controller parameters (`400 Bad Request`). `SellerProfilePatchRequest` uses `@Email` (allowing `null` when omitted), and services reject blank supplied strings or blank category/tag entries with `IllegalArgumentException`.
- **Custom Exceptions & Controller `try-catch`**: Services throw `ResourceNotFoundException`, `DuplicateResourceException`, and `IllegalArgumentException`. `SellerProfileController` and `ProductController` handle them with simple `try-catch` blocks returning `ResponseEntity` with `HttpStatus.NOT_FOUND` (`404`), `HttpStatus.CONFLICT` (`409`), or `HttpStatus.BAD_REQUEST` (`400`) without adding a global exception handler.
- **`PUT` Semantics (`*ReplaceRequest`)**: Replaces the full editable state while preserving the generated `id`. Required fields are validated; `null` descriptions are cleared, and `null`/empty tag/category lists clear the collection.

---

## PATCH Null-Handling Behavior

- Both omitted JSON keys (e.g., `{"shopDescription": "New bio"}`) and explicit JSON `null` values (e.g., `{"shopDescription": null, "email": null, "categories": null}`) deserialize to `null` on `SellerProfilePatchRequest` and `ProductPatchRequest`.
- In `SellerProfileService.patch` and `ProductService.patch`, each field is updated **only when its getter is non-null** (`!= null`).
- Consequently, **explicit `null` values in `PATCH` preserve the existing stored value** rather than clearing it, while patching one field leaves all other fields intact.
- Sending an empty array (e.g., `{"categories": []}` or `{"tags": []}`) is non-null and clears the collection. To clear optional text fields like `shopDescription` or `description`, use `PUT` (`*ReplaceRequest`) with `null`.

---

## Request Checklist (All 13 Endpoints + Error Cases)

1. `GET /api/profiles` -> `200` (`[]` when empty, list of `SellerProfileResponse` when populated)
2. `POST /api/profiles` -> `201` on valid input; `400` on blank `shopName`, invalid `email`, or blank category; `409` on duplicate email (case-insensitive)
3. `GET /api/profiles/{id}` -> `200` when found; `404` when missing
4. `PUT /api/profiles/{id}` -> `200` replacing full editable state (preserving `id`); `400` on invalid input; `404` when missing; `409` on email belonging to another profile
5. `PATCH /api/profiles/{id}` -> `200` updating only supplied non-null fields (preserving omitted and explicit `null` fields); `400` on invalid supplied value; `404` when missing; `409` on conflicting email
6. `GET /api/profiles/search?tag=...` -> `200` with distinct matching profiles (case-insensitive complete tag) or `[]` when unmatched; `400` when `tag` is missing or blank
7. `GET /api/listings` -> `200` (`[]` when empty, list of `ProductResponse` with `ownerId`)
8. `POST /api/listings` -> `201` when `ownerId` exists; `400` on blank `name`, null `ownerId`, or blank tag; `404` when `ownerId` does not exist
9. `GET /api/listings/{id}` -> `200` when found; `404` when missing
10. `PUT /api/listings/{id}` -> `200` replacing full editable state (including owner reassignment); `400` on invalid input; `404` when product or owner is missing
11. `PATCH /api/listings/{id}` -> `200` updating only supplied non-null fields (preserving omitted and explicit `null` fields); `400` on invalid supplied value; `404` when product or new owner is missing
12. `GET /api/listings/search?tag=...` -> `200` with distinct matching products (case-insensitive complete tag) or `[]` when unmatched; `400` when `tag` is missing or blank
13. `GET /api/listings/by-owner/{ownerId}` -> `200` with owner's listings (or `[]` if owner has none); `404` if `ownerId` does not exist

---

## Verification Results

- **Maven Build & Context Test (`.\mvnw.cmd package`)**:
  - `IndependentMakersMarketplaceApplicationTests` (`contextLoads`): `1` test run, `0` failures, `0` errors, `0` skipped; packaged `target/independent-makers-marketplace-0.0.1-SNAPSHOT.jar` (`BUILD SUCCESS`).
- **Live HTTP Verification & Restart Persistence (`target/independent-makers-marketplace-0.0.1-SNAPSHOT.jar` against MySQL 8.0)**:
  - Verified all 13 endpoints and error conditions via HTTP requests on JVM Run 1 against an isolated MySQL schema (`independent_makers_marketplace_test`, preserving dev data):
    - Empty `GET /api/profiles` and `GET /api/listings` (`200 []`)
    - Profile creation (`201` for `Clay Studio` `id=71` and `Timber Studio` `id=72`), case-insensitive duplicate email (`409`), `@Email`/`@NotBlank`/blank-category validation (`400`), missing profile (`404`)
    - `PUT /api/profiles/{id}` (`200`, clearing `shopDescription: null`, `409`/`400`/`404` error checks) and `PATCH /api/profiles/{id}` (`200` preserving omitted & explicit `null`, `409`/`400`/`404` error checks)
    - Profile tag search (`?tag=CERAMICS` -> `200`, partial `?tag=ceram` -> `200 []`, blank/missing tag -> `400`)
    - Product creation (`201` for `Glazed tea mug` `id=21`, missing owner -> `404`, null owner / blank name -> `400`), retrieval (`200`/`404`), `PUT` & `PATCH` updates and error checks (`200`/`400`/`404`)
    - Product tag search (`?tag=DRINKWARE` -> `200` returning all tags, partial `?tag=drink` -> `200 []`, empty tag -> `400`) and owner lookup (`200` populated, `200 []` for `Timber Studio`, `404` for unknown owner `999999`)
  - Stopped JVM Run 1, started JVM Run 2 against the same database, and confirmed persisted `SellerProfile` (`id=71`, `id=72`) and `Product` (`id=21`) records via `GET` list, by-id, search, and by-owner endpoints (`200 OK`).
  - Also verified startup of the simplified JAR against the default `independent_makers_marketplace` database (`GET /api/profiles` -> `200 OK` with persisted dev records).
