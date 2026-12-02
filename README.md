# Spring Boot JWT Authentication System

A backend authentication system built using Spring Boot, Spring Security, JWT, Redis, and PostgreSQL. This project implements stateless authentication using short-lived access tokens and refresh tokens with server-side session management.

## 🚀 Features

- **User Registration:** Register new users with email and password validation.
- **User Login:** Authenticate users using email and password.
- **JWT Authentication:** Generate signed JWT access and refresh tokens.
- **Access Token:** Short-lived access token with a 15-minute expiration.
- **Refresh Token:** Long-lived refresh token with a 7-day expiration.
- **Refresh Token Rotation:** Generate new access and refresh tokens when a valid refresh token is used.
- **Session Management:** Maintain refresh-token sessions using Redis.
- **Token Revocation:** Invalidate a session by deleting its Redis entry during logout.
- **Password Change:** Change passwords after verifying the existing password.
- **Password Encryption:** Hash passwords using BCrypt.
- **Login Rate Limiting:** Implement a Redis-based Token Bucket algorithm using Lua scripts.
- **Input Validation:** Validate incoming requests using Jakarta Bean Validation.
- **Global Exception Handling:** Handle authentication, database, Redis, and validation exceptions.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot 3.3.12 | Backend Framework |
| Spring Security | Security and Authentication |
| Spring Data JPA | Database Operations |
| Spring Data Redis | Redis Integration |
| JWT (JJWT 0.11.5) | Token Generation and Validation |
| PostgreSQL 17 | Relational Database |
| Redis 7 | Session Management and Rate Limiting |
| BCrypt | Password Hashing |
| Maven | Dependency Management |
| Docker Compose | Infrastructure Management |

## 🔐 Authentication Flow

### 1. User Registration

- User submits username, email, and password.
- Validate the incoming request.
- Check whether the email already exists.
- Hash the password using BCrypt.
- Store the user details in PostgreSQL.

### 2. User Login

- User submits email and password.
- Apply Redis-based rate limiting.
- Retrieve the user from PostgreSQL.
- Verify the password using BCrypt.
- Generate an access token and refresh token.
- Generate a unique session ID.
- Store the refresh-token hash and session information in Redis.

### 3. Access Token

- Access tokens are signed JWTs.
- Token expiration is 15 minutes.
- Contains the user ID, email, session ID, and token type.
- Used for authenticated logout operations.

### 4. Refresh Token

- Refresh tokens have a 7-day expiration.
- Their hashes are stored in Redis instead of storing the original refresh tokens.
- Each refresh token is associated with a unique session ID.
- When a refresh request arrives, validate the JWT and compare its hash with the stored hash.
- Generate a new access token and refresh token.
- Replace the old refresh-token hash in Redis.

This implements refresh-token rotation and prevents reuse of previously rotated refresh tokens.

### 5. Logout

- The user sends an access token.
- Validate the token and identify its session ID.
- Delete the corresponding session from Redis.
- Future requests using tokens associated with that session will fail session validation.

### 6. Password Change

- User provides email, current password, and new password.
- Verify the current password using BCrypt.
- Hash the new password.
- Update the password in PostgreSQL.

## ⚡ Redis Implementation

Redis is used for two major purposes.

### Session Management

Each login creates a unique session in Redis.

Session information includes:

- User ID
- User email
- Refresh-token hash
- Session expiration

Redis operations are implemented using Lua scripts for atomic execution of important session-management operations.

### Login Rate Limiting

A Token Bucket algorithm is implemented using Redis and Lua scripts.

Current configuration:

- Bucket capacity: 5 requests.
- Refill interval: 10 seconds per token.
- Rate limiting is applied using the user's email as the key.

This helps restrict repeated login attempts.

## 📌 API Endpoints

Base URL:

`http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/signUp` | Register a new user |
| POST | `/auth/login` | Authenticate and generate tokens |
| POST | `/auth/refresh` | Generate new access and refresh tokens |
| POST | `/auth/logout` | Logout and invalidate the session |
| PUT | `/auth/pass` | Change the user's password |

### Token Usage

For logout:

`Authorization: Bearer <ACCESS_TOKEN>`

For refresh:

`Authorization: Bearer <REFRESH_TOKEN>`

## 🗄️ Database

PostgreSQL is used to store user information.

The user table contains:

- `id`
- `user_name`
- `email`
- `user_password`
- `created_at`
- `updated_at`
- `is_active`

Redis stores session information and login rate-limiting data.

## ⚙️ Getting Started

### Prerequisites

- Java 21
- Maven
- Docker Desktop
- PostgreSQL (if not using Docker)
- Redis (if not using Docker)

### 1. Clone the Repository

```bash
git clone https://github.com/ayush-shivakumar/spring-boot-jwt-authentication.git
```

```bash
cd spring-boot-jwt-authentication
```

### 2. Start PostgreSQL and Redis

The project includes Docker Compose configuration.

Set the PostgreSQL password as an environment variable before starting the containers.

```bash
docker compose -f infrastructure/docker-compose.yml up -d
```

### 3. Configure Environment Variables

Configure the following environment variables in your IDE or system:

| Variable | Description |
|---|---|
| `JWT_SECRET` | Secret key used for signing JWTs |
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `POSTGRES_PASSWORD` | Password used by the PostgreSQL Docker container |
| `REDIS_HOST` | Redis hostname |
| `REDIS_PORT` | Redis port |

Never commit actual passwords, JWT secrets, or other credentials to GitHub.

### 4. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or run the main Spring Boot application class:

`JwtAuthProjectApplication.java`

The application starts on:

`http://localhost:8080`

## 📂 Project Structure

```text
src/main/java/com/ayush/jwt_auth_project
│
├── controller
│   └── AuthenticationController.java
│
├── DTO
│   ├── JWTDTO
│   ├── authDTO
│   └── redisDTO
│
├── customConfig
│   ├── CustomConfig.java
│   ├── JwtConfigProperties.java
│   └── SHAHashUtil.java
│
├── exceptionHandler
│   └── GlobalException.java
│
├── model
│   └── Users.java
│
├── redis
│
├── repository
│   └── UserRepository.java
│
├── securityConfig
│   ├── JWTFilter.java
│   └── JWTUtil.java
│
└── service
    ├── AuthService.java
    ├── SignUpService.java
    └── RedisTokenBucketService.java

infrastructure
├── docker-compose.yml
└── init-databases.sql
```

## 🎯 Learning Objectives

This project was developed to understand and implement:

- JWT-based stateless authentication.
- Spring Security filter implementation.
- Access token and refresh token lifecycle.
- Refresh token rotation.
- Redis-based session management.
- Atomic Redis operations using Lua scripts.
- Token Bucket rate-limiting algorithm.
- Secure password storage using BCrypt.
- Integration of Spring Boot with PostgreSQL and Redis.

## 👨‍💻 Author

**Ayush Shivakumar**

GitHub: [ayush-shivakumar](https://github.com/ayush-shivakumar)
