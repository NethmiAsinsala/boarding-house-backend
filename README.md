# Boarding House Management System Backend

This project uses a simple feature-based Spring Boot structure so a beginner can find and understand related code easily.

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
- Validation and readable API errors
- Initial database migration
- Unit and security integration tests

## Package structure

```text
com.bhms
  common/    Shared error and status classes
  security/  Authentication and authorization
  user/      User-account feature
  room/      Room and bed management
  tenant/    Tenant registration and profiles
  application/ Accommodation application workflow
  allocation/ Automatic room and bed allocation
```

Later features will be added in their own folders, such as `room`, `application`, `billing` and `checkout`.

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

## Run tests

In IntelliJ IDEA, open the **Maven** tool window and run:

```text
Lifecycle > test
```

Or use:

```text
mvn test
```
