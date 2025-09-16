# Fitness Tracker System - Utsav Chavda

A comprehensive RESTful API for managing fitness tracking, workout plans, and activity logs. Built with Spring Boot, this application provides secure endpoints for users to manage their fitness journey.

## Features

- **User Management**: Complete user registration, authentication, and profile management
- **Workout Plans**: Create, manage, and track workout plans with different difficulty levels and types
- **Activity Logging**: Log daily activities with detailed tracking of calories, duration, and performance metrics
- **Security**: JWT-based authentication with role-based access control
- **API Documentation**: Comprehensive Swagger/OpenAPI documentation
- **Database**: PostgreSQL database 
- **Testing**: Comprehensive unit and integration tests with high coverage

## Technology Stack

- **Backend**: Spring Boot 3.5.5
- **Database**: PostgreSQL (Development)
- **Security**: Spring Security with JWT
- **Documentation**: Swagger/OpenAPI 3
- **Testing**: JUnit 5, Mockito
- **Build Tool**: Maven
- **Java Version**: 17

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher (for production)
- Postgres Database (for development - included)

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd FitnessTrackerSystem
```

### 2. Build the Application

```bash
mvn clean install
```

### 3. Database Setup

#### Option A: PostgreSQL (Default/Production)
1. Install PostgreSQL 12 or higher
2. Create a database:
   ```sql
   CREATE DATABASE fitnesstrackersystem;
   ```
3. Update database credentials in `application.properties` if needed
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

### 4. Run the Application

```bash
# For PostgreSQL (default)
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 5. Access the Application

- **API Documentation**: http://localhost:8080/swagger-ui.html
  - JDBC URL: `jdbc:postgresql://localhost:5432/fitnesstrackersystem`
  - Username: `postgres`
  - Password: `postgres`

## API Endpoints

### Authentication

| Method | Endpoint | Description | Access |
|--------|----------|-------------|---------|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | User login | Public |
| GET | `/api/auth/validate` | Validate JWT token | Authenticated |

### User Management

| Method | Endpoint | Description | Access |
|--------|----------|-------------|---------|
| GET | `/api/users` | Get all users | Admin |
| GET | `/api/users/{id}` | Get user by ID | Owner/Admin |
| PUT | `/api/users/{id}` | Update user | Owner/Admin |
| DELETE | `/api/users/{id}` | Delete user | Owner/Admin |
| GET | `/api/users/role/{role}` | Get users by role | Admin |
| GET | `/api/users/fitness-level/{level}` | Get users by fitness level | Admin/Trainer |
| GET | `/api/users/age-range` | Get users by age range | Admin/Trainer |
| GET | `/api/users/active` | Get active users | Admin/Trainer |
| GET | `/api/users/search` | Search users by name | Admin/Trainer |
| GET | `/api/users/check-username` | Check username availability | Public |
| GET | `/api/users/check-email` | Check email availability | Public |

### Workout Plans

| Method | Endpoint | Description | Access |
|--------|----------|-------------|---------|
| POST | `/api/workout-plans` | Create workout plan | Authenticated |
| GET | `/api/workout-plans/{id}` | Get workout plan by ID | Authenticated |
| GET | `/api/workout-plans/user/{userId}` | Get user's workout plans | Authenticated |
| GET | `/api/workout-plans/user/{userId}/active` | Get user's active plans | Authenticated |
| PUT | `/api/workout-plans/{id}` | Update workout plan | Owner |
| DELETE | `/api/workout-plans/{id}` | Delete workout plan | Owner |
| PATCH | `/api/workout-plans/{id}/toggle-status` | Toggle plan status | Owner |
| GET | `/api/workout-plans/difficulty/{level}` | Get plans by difficulty | Authenticated |
| GET | `/api/workout-plans/type/{type}` | Get plans by type | Authenticated |
| GET | `/api/workout-plans/search` | Search plans by name | Authenticated |
| GET | `/api/workout-plans/user/{userId}/stats` | Get plan statistics | Owner |

### Activity Logs

| Method | Endpoint | Description | Access |
|--------|----------|-------------|---------|
| POST | `/api/activity-logs` | Create activity log | Authenticated |
| GET | `/api/activity-logs/{id}` | Get activity log by ID | Authenticated |
| GET | `/api/activity-logs/user/{userId}` | Get user's activity logs | Authenticated |
| GET | `/api/activity-logs/user/{userId}/date/{date}` | Get logs by date | Authenticated |
| GET | `/api/activity-logs/user/{userId}/date-range` | Get logs by date range | Authenticated |
| PUT | `/api/activity-logs/{id}` | Update activity log | Owner |
| DELETE | `/api/activity-logs/{id}` | Delete activity log | Owner |
| GET | `/api/activity-logs/user/{userId}/activity-type/{type}` | Get logs by activity type | Authenticated |
| GET | `/api/activity-logs/user/{userId}/intensity/{level}` | Get logs by intensity | Authenticated |
| GET | `/api/activity-logs/user/{userId}/search` | Search logs by name | Authenticated |
| GET | `/api/activity-logs/user/{userId}/stats` | Get activity statistics | Owner |
| GET | `/api/activity-logs/user/{userId}/recent` | Get recent logs | Authenticated |

## Data Models

### User

```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "age": 30,
  "gender": "MALE",
  "height": 175.0,
  "weight": 70.0,
  "fitnessLevel": "INTERMEDIATE",
  "role": "USER",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00"
}
```

### WorkoutPlan

```json
{
  "id": 1,
  "planName": "Beginner Strength Training",
  "description": "A 12-week strength training program for beginners",
  "difficultyLevel": "BEGINNER",
  "durationWeeks": 12,
  "sessionsPerWeek": 3,
  "sessionDurationMinutes": 60,
  "planType": "STRENGTH_TRAINING",
  "isActive": true,
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00"
}
```

### ActivityLog

```json
{
  "id": 1,
  "activityName": "Morning Run",
  "notes": "Great run in the park",
  "activityDate": "2024-01-01",
  "startTime": "07:00:00",
  "endTime": "08:00:00",
  "durationMinutes": 60,
  "caloriesBurned": 500.0,
  "activityType": "RUNNING",
  "intensityLevel": "MODERATE",
  "distanceKm": 5.0,
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00"
}
```

## Authentication

The API uses JWT (JSON Web Token) for authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

### User Roles

- **USER**: Basic user with access to their own data
- **TRAINER**: Can view user data for training purposes
- **ADMIN**: Full access to all resources

## Configuration

### Application Properties

The application supports multiple profiles for different environments:

#### Default Configuration (PostgreSQL)
```properties
# Server Configuration
server.port=8080

# Database Configuration (PostgreSQL - Default)
spring.datasource.driver=org.postgresql.Driver
spring.datasource.url=jdbc:postgresql://localhost:5432/fitnesstrackersystem
spring.datasource.username=postgres
spring.datasource.password=postgres

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT Configuration
jwt.secret=jQ1M3yS4XzTn2i0OaBqL84FjK+JxEw9Oa0Y7FsXQqG3ZyV7m9j1I9d2HjQ8l7fQzE+YnP+Rz9cQfS0Lt5eJ8+g==
jwt.expiration=86400000

# Swagger Configuration
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

#### Development Configuration
```properties

# Database Configuration (PostgreSQL for Development)
spring.datasource.driver=org.postgresql.Driver
spring.datasource.url=jdbc:postgresql://localhost:5432/fitnesstrackersystem
spring.datasource.username=your_username
spring.datasource.password=your_password

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
```

## Testing

### Run Tests

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report
```

### Test Coverage

The project includes comprehensive unit tests with high coverage:
- Service layer tests with Mockito
- Controller tests with MockMvc
- Security tests
- Integration tests

## API Usage Examples

### 1. Register a New User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "age": 30,
    "gender": "MALE",
    "height": 175.0,
    "weight": 70.0,
    "fitnessLevel": "INTERMEDIATE"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### 3. Create a Workout Plan

```bash
curl -X POST "http://localhost:8080/api/workout-plans?userId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "planName": "Beginner Strength Training",
    "description": "A 12-week strength training program",
    "difficultyLevel": "BEGINNER",
    "durationWeeks": 12,
    "sessionsPerWeek": 3,
    "sessionDurationMinutes": 60,
    "planType": "STRENGTH_TRAINING"
  }'
```

### 4. Log an Activity

```bash
curl -X POST "http://localhost:8080/api/activity-logs?userId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "activityName": "Morning Run",
    "notes": "Great run in the park",
    "activityDate": "2024-01-01",
    "startTime": "07:00:00",
    "endTime": "08:00:00",
    "activityType": "RUNNING",
    "intensityLevel": "MODERATE",
    "distanceKm": 5.0,
    "caloriesBurned": 500.0
  }'
```

## Error Handling

The API returns appropriate HTTP status codes and error messages:

- **400 Bad Request**: Invalid input data or validation errors
- **401 Unauthorized**: Authentication required or invalid credentials
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource already exists
- **500 Internal Server Error**: Unexpected server error

### Error Response Format

```json
{
  "status": 400,
  "message": "Validation failed",
  "validationErrors": {
    "username": "Username is required",
    "email": "Email should be valid"
  },
  "path": "/api/users",
  "timestamp": "2024-01-01T10:00:00"
}
```

## Development

### Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/coachbar/fitnesstrackersystem/
│   │       ├── controller/     # REST controllers
│   │       ├── service/        # Business logic
│   │       ├── repository/     # Data access
│   │       ├── model/          # Entity models
│   │       ├── security/       # Security configuration
│   │       ├── exception/      # Exception handling
│   │       └── config/         # Configuration classes
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/coachbar/fitnesstrackersystem/
            ├── controller/     # Controller tests
            ├── service/        # Service tests
            └── integration/    # Integration tests
```

### Version 1.0.0
- Initial release
- User management with JWT authentication
- Workout plan management
- Activity logging
- Comprehensive API documentation
- Unit and integration tests
- Security with role-based access control

### Unit tests with coverage reports.
![img.png](img.png)

### Swagger UI for Fitness Tracker System
![img_2.png](img_2.png)