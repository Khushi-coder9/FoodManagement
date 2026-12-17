# Smart Food Waste Management & Donation System

A beginner-friendly Spring Boot MVP that connects food donors with NGOs. It uses a conventional **Controller → Service → Repository → Entity** structure, MySQL, and a small browser interface. It intentionally avoids security frameworks, Docker, microservices, and messaging infrastructure.

## Requirements

- Java 17 or newer
- Maven 3.6+
- MySQL 8+ running on `localhost:3306`

## Project layout

```text
src/main/java/com/foodwaste/
├── controller/       # REST endpoints and centralized API error handling
├── dto/              # Validated request and response objects
├── entity/           # JPA entities and enums
├── exception/        # Simple application exceptions
├── repository/       # Spring Data JPA repositories
├── service/          # Donation and registration workflows
└── FoodDonationApplication.java
src/main/resources/
├── application.properties
├── schema.sql
└── static/index.html
```

## Run locally

1. Create the database in MySQL:

   ```sql
   CREATE DATABASE food_donation_db;
   ```

2. Set database credentials if needed. The default configuration uses MySQL user `root` with an empty password:

   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=your_mysql_password
   ```

   The JDBC URL and defaults are in `src/main/resources/application.properties`.

3. Start the app from the project directory:

   ```bash
   mvn spring-boot:run
   ```

   `schema.sql` creates the tables and inserts demo data on startup. Hibernate validates the entity/table mappings. Open [http://localhost:8080](http://localhost:8080) for the visual demo. The sample donors and NGOs have IDs `1` and `2`.

4. Build and run tests:

   ```bash
   mvn test
   ```

## Data model

- **Donor**: name, organization type (`RESTAURANT`, `HOSTEL`, `HOTEL`, `EVENT`), phone, email, address.
- **NGO**: name, contact person, phone, email, address.
- **Donation**: donor, food details, quantity in kg, pickup location, expiry, status, and creation time. Donation statuses are `AVAILABLE`, `REQUESTED`, `ACCEPTED`, `COLLECTED`.
- **CollectionRequest**: donation, NGO, request status (`PENDING`, `ACCEPTED`, `REJECTED`), and request time.

## REST API

All endpoints are under `/api`. JSON request/response bodies use enum values in uppercase. Dates use ISO local date-time format, for example `2026-12-18T18:30:00`.

| Method | Endpoint | Purpose | Success |
|---|---|---|---|
| `POST` | `/api/donors` | Register a donor | `201 Created` |
| `POST` | `/api/ngos` | Register an NGO | `201 Created` |
| `POST` | `/api/donations` | Post food (starts as `AVAILABLE`) | `201 Created` |
| `GET` | `/api/donations/available` | List unexpired available food | `200 OK` |
| `POST` | `/api/donations/{id}/request` | Request pickup for a donation | `201 Created` |
| `PUT` | `/api/donations/{id}/status` | Accept, reject, or mark collected | `200 OK` |
| `GET` | `/api/donations/statistics` | Get donation and collection totals | `200 OK` |

### Register a donor

`POST /api/donors`

```json
{
  "name": "Green Garden Cafe",
  "organizationType": "RESTAURANT",
  "phone": "555-0101",
  "email": "cafe@example.com",
  "address": "12 Market Street"
}
```

### Register an NGO

`POST /api/ngos`

```json
{
  "name": "Community Food Share",
  "contactPerson": "Avery Patel",
  "phone": "555-0201",
  "email": "share@example.org",
  "address": "20 Hope Avenue"
}
```

### Post a donation

`POST /api/donations` (expiry must be in the future)

```json
{
  "donorId": 1,
  "foodName": "Fresh vegetable curry",
  "foodType": "VEG",
  "quantityKg": 8.5,
  "pickupLocation": "12 Market Street",
  "expiryTime": "2026-12-18T18:30:00"
}
```

Food type is `VEG` or `NON_VEG`. The response contains the assigned donation ID and `AVAILABLE` status.

### View and request available food

`GET /api/donations/available` returns an array; expired donations are excluded.

`POST /api/donations/1/request`

```json
{
  "ngoId": 1
}
```

This creates a `PENDING` collection request and changes the donation to `REQUESTED`. A donation can only have one active request at a time.

### Manage the request

`PUT /api/donations/1/status`

Accept a request:

```json
{
  "status": "ACCEPTED"
}
```

Mark an accepted donation collected:

```json
{
  "status": "COLLECTED"
}
```

Reject a pending request:

```json
{
  "status": "REJECTED"
}
```

`REJECTED` is a workflow command, not a donation status: it marks the collection request rejected and returns the donation to `AVAILABLE`. Allowed transitions are `REQUESTED → ACCEPTED → COLLECTED`, or `REQUESTED → REJECTED → AVAILABLE`.

### Statistics

`GET /api/donations/statistics` returns the total number and weight of donations plus the number and weight of donations currently marked collected:

```json
{
  "totalDonationsCount": 3,
  "totalQuantityKg": 24.5,
  "collectedDonationsCount": 1,
  "collectedQuantityKg": 4.0
}
```

### Errors

Errors use a small JSON body such as `{"error":"Donation 99 was not found"}`. Invalid input returns `400`, missing records return `404`, and invalid workflow transitions or duplicate unique emails return `409`.

## Demo interface

The static page at `/` includes donor/NGO registration, donation posting, available food requests, request status controls, and a live statistics dashboard. Since this is an MVP without authentication, the status controls are intentionally open for demonstration.
