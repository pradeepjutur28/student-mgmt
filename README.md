# Student Management Application

A Spring Boot REST API for managing students and their enrolled courses with JWT-based authentication.

## Features

- **JWT Authentication**: Secure login with token-based authentication
- **Student Management**: CRUD operations for students
- **Course Management**: CRUD operations for courses
- **Enrollment System**: Enroll/unenroll students from courses
- **In-Memory H2 Database**: No external database setup required

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security with JWT
- Spring Data JPA
- H2 In-Memory Database
- Lombok
- Maven

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Running the Application

```bash
# Clone or navigate to the project directory
cd student-mgmt

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Default Users

All users have the password: `password123`

| Username | Password    | Role    |
|----------|-------------|---------|
| admin    | password123 | ADMIN   |
| user     | password123 | USER    |
| teacher  | password123 | TEACHER |

## API Endpoints

### Authentication

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin"
}
```

### Students

All student endpoints require authentication. Include the JWT token in the Authorization header:
```
Authorization: Bearer <your-token>
```

#### Get All Students
```http
GET /api/students
```

#### Get Student by ID
```http
GET /api/students/{id}
```

#### Create Student
```http
POST /api/students
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@email.com"
}
```

#### Update Student
```http
PUT /api/students/{id}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@email.com"
}
```

#### Delete Student
```http
DELETE /api/students/{id}
```

#### Get Student's Courses
```http
GET /api/students/{id}/courses
```

#### Enroll Student in Course
```http
POST /api/students/{id}/enroll
Content-Type: application/json

{
  "courseId": 1
}
```

#### Unenroll Student from Course
```http
DELETE /api/students/{studentId}/unenroll/{courseId}
```

### Courses

All course endpoints require authentication.

#### Get All Courses
```http
GET /api/courses
```

#### Get Course by ID
```http
GET /api/courses/{id}
```

#### Create Course
```http
POST /api/courses
Content-Type: application/json

{
  "name": "Introduction to Python",
  "code": "CS102",
  "description": "Learn Python programming basics",
  "credits": 3
}
```

#### Update Course
```http
PUT /api/courses/{id}
Content-Type: application/json

{
  "name": "Advanced Python",
  "code": "CS202",
  "description": "Advanced Python concepts",
  "credits": 4
}
```

#### Delete Course
```http
DELETE /api/courses/{id}
```

#### Get Students in Course
```http
GET /api/courses/{id}/students
```

## Sample Data

The application is pre-loaded with sample data:

### Courses
| ID | Name                              | Code    | Credits |
|----|-----------------------------------|---------|---------|
| 1  | Introduction to Computer Science  | CS101   | 3       |
| 2  | Calculus II                       | MATH201 | 4       |
| 3  | English Composition               | ENG102  | 3       |

### Students
| ID | Name       | Email                  | Enrolled Courses |
|----|------------|------------------------|------------------|
| 1  | John Doe   | john.doe@email.com     | CS101, MATH201   |
| 2  | Jane Smith | jane.smith@email.com   | CS101, ENG102    |
| 3  | Bob Wilson | bob.wilson@email.com   | MATH201          |

## H2 Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:studentdb`
- **Username**: `sa`
- **Password**: (leave empty)

## Example Usage with cURL

### 1. Login and get token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password123"}'
```

### 2. Get all students (use token from login)
```bash
curl http://localhost:8080/api/students \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 3. Create a new student
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"firstName":"Alice","lastName":"Johnson","email":"alice@email.com"}'
```

### 4. Enroll student in course
```bash
curl -X POST http://localhost:8080/api/students/1/enroll \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"courseId":3}'
```

## Project Structure

```
src/main/java/com/example/studentmgmt/
├── StudentMgmtApplication.java    # Main application class
├── config/
│   └── DataInitializer.java       # Sample data initialization
├── controller/
│   ├── AuthController.java        # Authentication endpoints
│   ├── CourseController.java      # Course CRUD endpoints
│   └── StudentController.java     # Student CRUD endpoints
├── dto/
│   ├── ApiResponse.java           # Generic API response
│   ├── CourseDTO.java             # Course data transfer object
│   ├── EnrollmentRequest.java     # Enrollment request body
│   ├── LoginRequest.java          # Login credentials
│   ├── LoginResponse.java         # Login response with token
│   └── StudentDTO.java            # Student data transfer object
├── entity/
│   ├── Course.java                # Course JPA entity
│   ├── Student.java               # Student JPA entity
│   └── User.java                  # User JPA entity
├── exception/
│   ├── GlobalExceptionHandler.java # Centralized exception handling
│   └── ResourceNotFoundException.java
├── repository/
│   ├── CourseRepository.java      # Course data access
│   ├── StudentRepository.java     # Student data access
│   └── UserRepository.java        # User data access
├── security/
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtUtil.java               # JWT token utilities
│   └── SecurityConfig.java        # Security configuration
└── service/
    ├── CourseService.java         # Course business logic
    └── StudentService.java        # Student business logic
```

## License

This project is for educational purposes.
