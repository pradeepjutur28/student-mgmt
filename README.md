
## Features

- **JWT Authentication**: Secure login with token-based authentication
- **Student Management**: CRUD operations for students
- **Course Management**: CRUD operations for courses
- **Enrollment System**: Enroll/unenroll students from courses
- **In-Memory H2 Database**: No external database setup required


# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Default Users


| Username | Password    | Role    |
|----------|-------------|---------|
| admin    | password123 | ADMIN   |
| user     | password123 | USER    |
| teacher  | password123 | TEACHER |


# Swagger url 
http://localhost:8080/student-mgmt/swagger-ui/index.html#/