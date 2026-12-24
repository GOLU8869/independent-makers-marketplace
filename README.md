# Independent Makers Marketplace — Lab 02

Spring Boot REST API for seller profiles and handmade product listings, backed by file-based H2.

## Run

Requires Java 21. From this directory:

```sh
./mvnw spring-boot:run
```

Base URL: `http://localhost:8080`. H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/marketdb;AUTO_SERVER=TRUE`, user `sa`, blank password).

## API

- `POST/GET /api/profiles`; `GET/PUT/PATCH /api/profiles/{id}`; `GET /api/profiles/search?tag=ceramics`
- `POST/GET /api/listings`; `GET/PUT/PATCH /api/listings/{id}`; `GET /api/listings/search?tag=drinkware`; `GET /api/listings/by-owner/{ownerId}`

Create endpoints return 201; reads and updates return 200. Request/response JSON uses shopName, contactEmail, shopDescription, categories for profiles; name, description, tags, ownerId for listings. PUT replaces editable fields. PATCH changes only supplied non-null fields. Duplicate seller emails return 409; missing records/owners return 404; invalid required fields return 400.

Example profile:

```json
{"shopName":"Clay Studio","contactEmail":"clay@example.test","shopDescription":"Makes ceramic kitchenware","categories":["ceramics"]}
```

Example listing:

```json
{"name":"Glazed tea mug","description":"Handmade blue stoneware mug","tags":["drinkware"],"ownerId":1}
```
