# Secure Authentication & Authorization Service

A production-grade, stateless **Authentication & Role-Based Access Control (RBAC)** microservice built with **Java 17**, **Spring Boot 4.2**, **Spring Security 7**, **JJWT (HS256)**, and **PostgreSQL (Neon)**.

---

## Key Features

- **Stateless JWT Authentication:** Issues signed HMAC-SHA256 tokens upon login and validates `Bearer` tokens on every request via a custom `OncePerRequestFilter`.
- **BCrypt Password Hashing:** Secures user credentials at rest using salted `BCryptPasswordEncoder`.
- **Role-Based Access Control (RBAC):** Enforces route-level and method-level authorization (`ROLE_USER`, `ROLE_ADMIN`).
- **Fine-Grained Account Ownership:** Uses `@PreAuthorize` with a custom `AccountSecurity` SpEL bean so users can only access their own profile while admins retain full visibility.
- **Standardized Security Error Responses:** Custom `AuthenticationEntryPoint`, `AccessDeniedHandler`, and `@RestControllerAdvice` return structured JSON payloads for `400`, `401`, `403`, and `409` responses.
- **Automated MockMvc Integration Suite:** End-to-end security tests verifying unauthenticated rejections, cross-account isolation, and admin privileges with transactional database rollback.

---

## Architecture & Request Flow

```text
Client Request (Authorization: Bearer <JWT>)
       │
       ▼
┌──────────────────────────────────────────────────────────┐
│                  Spring Security Filter Chain            │
│                                                          │
│  1. JwtAuthenticationFilter (OncePerRequestFilter)       │
│     ├─ Extracts & verifies JWT signature + expiration    │
│     └─ Populates SecurityContextHolder                   │
│                                                          │
│  2. Authorization & Exception Handlers                   │
│     ├─ Missing/Invalid Token ──► 401 Unauthorized (JSON) │
│     └─ Insufficient Role     ──► 403 Forbidden (JSON)    │
└──────────────────────────────────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────────────────────────┐
│             Controller & Method-Level Security           │
│                                                          │
│  @PreAuthorize("@accountSecurity.isOwnerOrAdmin(...)")   │
│     ├─ Owner / ROLE_ADMIN ───► 200 OK + Resource Payload │
│     └─ Non-Owner          ───► 403 Forbidden (JSON)    │
└──────────────────────────────────────────────────────────┘
       │
       ▼
┌──────────────────────────────────────────────────────────┐
│          Spring Data JPA / Hibernate 7 ──► PostgreSQL    │
└──────────────────────────────────────────────────────────┘

Tech Stack

• Language & Runtime: Java 17
• Framework: Spring Boot 4.2.1 (spring-boot-starter-webmvc, spring-boot-starter-security, spring-boot-starter-data-jpa, spring-boot-starter-validation)
• JWT Library: io.jsonwebtoken (JJWT 0.12.6)
• Database: PostgreSQL (Neon Serverless)
• Testing: JUnit 5, Spring MockMvc (spring-boot-starter-webmvc-test)

API Endpoints


Method	Endpoint	Access	Description	Success
POST
	/api/v1/auth/register	Public	Register a new user (ROLE_USER) with BCrypt hashing	201 Created
POST
	/api/v1/auth/login	Public	Authenticate credentials and issue signed JWT	200 OK
GET
	/api/v1/users/me	Authenticated	Retrieve current authenticated user's profile	200 OK
GET
	/api/v1/users/{id}	Owner or ROLE_ADMIN	Retrieve user profile by ID (403 for non-owners)	200 OK
GET
	/api/v1/admin/users	ROLE_ADMIN only	List all registered users (403 for ROLE_USER)	200 OK


Local Setup & Running


1. Prerequisites

• Java 17+
• Maven 3.9+
• A PostgreSQL instance (local or Neon)

2. Configure Environment Variables

Set the following environment variables before starting the application:
bash
export DB_URL="jdbc:postgresql://<your-host>/<your-db>?sslmode=require"
export DB_USERNAME="<your-db-username>"
export DB_PASSWORD="<your-db-password>"
export JWT_SECRET_KEY="<base64-encoded-256-bit-secret>"
export JWT_EXPIRATION="86400000"
Use code with caution.

3. Build & Run

bash
./mvnw spring-boot:run
Use code with caution.

4. Run Automated Security Tests

bash
./mvnw test
Use code with caution.
src/main/java/com/sunil/authservice
config
SecurityConfig.java
# Stateless filter chain, RBAC rules, 403 handler
controller
AdminController.java
# Admin-only endpoints (/api/v1/admin
AuthController.java
# Registration & login (/api/v1/auth/
UserController.java
# Profile & ownership-guarded endpoints (/api/v1/users/
dto
AuthResponse.java
LoginRequest.java
LoginResponse.java
RegisterRequest.java
entity
Role.java
# ROLE_USER, ROLE_ADMIN
User.java
# JPA entity implementing UserDetails
exception
GlobalExceptionHandler.java
# Unified JSON error responses (400/401/403/409)
repository
UserRepository.java
security
AccountSecurity.java
# SpEL ownership authorization logic
CustomUserDetailsService.java
JwtAuthenticationEntryPoint.java # 401 Unauthorized JSON handler
JwtAuthenticationFilter.java
# Bearer token validation filter
JwtService.java
# JWT generation & claim parsing
service
AuthService.java