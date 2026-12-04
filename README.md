# Boarding House Management System Backend

This project uses a simple layered Spring Boot structure so a beginner can immediately identify the responsibility of each class.

## Technology

- Java 17
- Spring Boot 3.5
- Spring Web
- Spring Security
- Spring Data JPA
- MySQL
- Flyway database migrations
- JUnit, Mockito and MockMvc

## Current features

- Public system-status endpoint
- Database-backed user accounts
- Four roles: `OWNER`, `WARDEN`, `ACCOUNTANT`, `TENANT`
- BCrypt password hashing
- Owner-only user-management endpoints
- Owner and Warden room-and-bed management endpoints
- Gender-designated rooms and bed availability statuses
- Protection against duplicate room/bed numbers and unsafe room deactivation
- Public tenant registration with BCrypt password hashing
- Tenant profiles and accommodation applications
- Warden/Owner application review with approval and rejection notes
- Automatic bed suggestions for approved applications
- Gender, room-type and floor-aware allocation ranking
- Safe bed reservation with confirmation and database locking
- Two-step check-in: Warden starts, Accountant completes payment
- Deposit and first-rent records with cash or bank-deposit methods
- Owner-approved deposit, utility and fee rate settings
- Monthly electricity and water meter readings with consumption calculation
- Validation that meter readings never decrease
- Validation and readable API errors
- Initial database migration
- Unit and security integration tests

## Package structure

```text
com.bhms
  controller/  REST API endpoints
  service/     Business rules and workflows
  repository/  Database access interfaces
  entity/      Database entity classes
  dto/         API request and response classes
  enums/       Fixed system values and statuses
  exception/   Exceptions and API error handling
  config/      Spring, security and OpenAPI configuration
  security/    Authentication implementation
```

New modules will follow these same layers instead of mixing different class responsibilities in one package.

## Database setup

The default database is `boarding_house_db` on local MySQL.

Set these environment variables when your local values are different:

```text
BHMS_DB_URL=jdbc:mysql://localhost:3306/boarding_house_db?createDatabaseIfNotExist=true&serverTimezone=Asia/Colombo
BHMS_DB_USERNAME=root
BHMS_DB_PASSWORD=your_mysql_password
```

## Initial Owner account

For the first local run, the application creates this account when it does not already exist:

```text
Username: owner
Password: Owner@123
```

Change the password before using real data. You can override it before startup with:

```text
BHMS_OWNER_USERNAME=owner
BHMS_OWNER_PASSWORD=a_strong_private_password
BHMS_OWNER_FULL_NAME=Boarding House Owner
```

## Run the application

In IntelliJ IDEA, open the **Maven** tool window and run:

```text
Plugins > spring-boot > spring-boot:run
```

If Maven is available on your command line, use:

```text
mvn spring-boot:run
```

The public status endpoint is:

```text
GET http://localhost:8080/api/status
```

Use HTTP Basic authentication during this first backend stage:

```text
GET http://localhost:8080/api/auth/me
Authorization: Basic owner:Owner@123
```

## Owner user-management endpoints

```text
GET  /api/admin/users
POST /api/admin/users
```

Example create-user body:

```json
{
  "username": "warden",
  "password": "StrongPassword123",
  "fullName": "Boarding House Warden",
  "role": "WARDEN"
}
```

## Swagger UI

Start the application and open:

```text
http://localhost:8080/swagger-ui/index.html
```

The raw OpenAPI document is available at:

```text
http://localhost:8080/v3/api-docs
```

Use Swagger's **Authorize** button with the Owner username and password when testing protected endpoints.

## Room and bed endpoints

The `OWNER` and `WARDEN` roles can use these endpoints:

```text
GET   /api/rooms
GET   /api/rooms/{roomId}
POST  /api/rooms
PUT   /api/rooms/{roomId}
PATCH /api/rooms/{roomId}/active-status
POST  /api/rooms/{roomId}/beds
PATCH /api/rooms/beds/{bedId}/status
```

Example room body:

```json
{
  "roomNumber": "A-01",
  "floor": 1,
  "genderDesignation": "FEMALE",
  "roomType": "SHARED",
  "monthlyRent": 15000.00
}
```

## Tenant and application endpoints

Tenant registration does not require authentication:

```text
POST /api/tenant-registration
```

Tenant-only endpoints:

```text
GET  /api/tenants/me
PUT  /api/tenants/me
POST /api/applications
GET  /api/applications/me
```

Owner and Warden endpoints:

```text
GET   /api/tenants
GET   /api/applications
GET   /api/applications?status=SUBMITTED
PATCH /api/applications/{applicationId}/decision
```

## Room allocation endpoints

Owner and Warden:

```text
GET  /api/allocations
GET  /api/allocations/applications/{applicationId}/suggestion
POST /api/allocations/applications/{applicationId}/confirm
```

Confirm an allocation using the bed returned by the suggestion endpoint:

```json
{
  "bedId": 1
}
```

Tenant:

```text
GET /api/allocations/me
```

## Check-in and deposit endpoints

Warden or Owner starts check-in for a reserved allocation:

```text
POST /api/check-ins/allocations/{allocationId}
```

Accountant or Owner records the deposit and first rent:

```text
POST /api/check-ins/{checkInId}/financial-record
```

Staff can list check-ins and the Tenant can view their own:

```text
GET /api/check-ins
GET /api/check-ins?status=PENDING_PAYMENT
GET /api/check-ins/me
```

## Rate and tariff endpoints

```text
POST  /api/rates
GET   /api/rates
GET   /api/rates?type=ELECTRICITY_PER_UNIT&status=APPROVED
GET   /api/rates/active/{rateType}
PATCH /api/rates/{rateId}/decision
```

The Accountant proposes rates. The Owner approves or rejects them.

## Utility reading endpoints

```text
POST /api/utility-readings
GET  /api/utility-readings
GET  /api/utility-readings?roomId=1&type=ELECTRICITY
```

The first reading establishes the meter baseline. Later readings calculate consumed units from the previous month and cannot be lower than the previous reading.

## Run tests

In IntelliJ IDEA, open the **Maven** tool window and run:

```text
Lifecycle > test
```

Or use:

```text
mvn test
```
