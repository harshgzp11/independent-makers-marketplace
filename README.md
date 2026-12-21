# Independent Makers Marketplace (SST Lab 02)

Spring Boot REST API for managing independent maker shop profiles (`SellerProfile`) and handmade product listings (`Product`), persisted in MySQL with Spring Data JPA.

The Maven project resides in [`independent-makers-marketplace/`](independent-makers-marketplace/).

- **Full documentation, API examples, DTO decisions, PATCH null-handling, and verification results**: [`independent-makers-marketplace/README.md`](independent-makers-marketplace/README.md)
- **Postman v2.1 collection (all 13 endpoints + validation/error checks)**: [`independent-makers-marketplace/independent-makers-marketplace.postman_collection.json`](independent-makers-marketplace/independent-makers-marketplace.postman_collection.json)

## Quick Start

1. Create the MySQL database:
   ```sql
   CREATE DATABASE IF NOT EXISTS independent_makers_marketplace;
   ```
2. Set `DB_PASSWORD` (and optionally `DB_USERNAME`, `DB_URL`):
   ```powershell
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "<your-mysql-password>"
   ```
3. Build, test, or run from [`independent-makers-marketplace/`](independent-makers-marketplace/):
   ```powershell
   cd independent-makers-marketplace
   .\mvnw.cmd test
   .\mvnw.cmd spring-boot:run
   ```

## Summary

- **Entities**: `SellerProfile`, `Product` (`edu.sst.independentmakersmarketplace.entity`)
- **Controllers**: `SellerProfileController` (`/api/profiles`, 6 endpoints) and `ProductController` (`/api/listings`, 7 endpoints) with simple `try-catch` error mapping (`400`, `404`, `409`)
- **Services & Repositories**: `SellerProfileService`, `ProductService`, `SellerProfileRepository`, `ProductRepository`
- **Exceptions**: `ResourceNotFoundException`, `DuplicateResourceException`, `IllegalArgumentException`
- **DTOs**: `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` classes for both resources (`@Valid`, `@NotBlank`, `@NotNull`, `@Email`)
- **Verification**: Maven build + `IndependentMakersMarketplaceApplicationTests` (`1` test passed) and live HTTP verification across all 13 endpoints, validation/error statuses, and two-JVM MySQL restart persistence.
