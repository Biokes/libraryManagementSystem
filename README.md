# Library Management System API

A RESTful API for managing books and authors in a library system, built with Spring Boot 3.x and secured with Spring Security.

## Technical Stack

- **Java Version**: 17/21
- **Framework**: Spring Boot 3.x
- **Build Tool**: Maven
- **Database**: H2 (In-memory)
- **Security**: Spring Security with Basic Authentication

## Features

- Manage Authors (Create, Read)
- Manage Books (Create, Read, Update, Delete)
- One-to-Many relationship between Authors and Books
- Cascading delete (deleting an author removes all their books)
- Basic Authentication for write operations
- Field validation for all entities
- H2 Console for database inspection

## Prerequisites

- Java 17 or 21
- Maven 3.6+

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd library
```

### 2. Build the Project

```bash
mvnw clean install
```

### 3. Run the Application

```bash
mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Access H2 Console (Optional)

Visit `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:librarySystem`
- **Username**: `abbey`
- **Password**: (leave blank)

## Authentication

The API uses Basic Authentication:

- **Username**: `librarian`
- **Password**: `password`

**Authorization Rules**:
- GET requests are public (no authentication required)
- POST, PUT, DELETE requests require authentication

## API Endpoints

### Author Endpoints

#### Create Author
```bash
POST /api/author/create
Content-Type: application/json
Authorization: Basic bGlicmFyaWFuOnBhc3N3b3Jk

{
  "name": "J.K. Rowling",
  "email": "jk.rowling@example.com"
}
```

**Response**:
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "J.K. Rowling",
    "email": "jk.rowling@example.com"
  }
}
```

### Book Endpoints

#### Create Book
```bash
POST /api/books/
Content-Type: application/json
Authorization: Basic bGlicmFyaWFuOnBhc3N3b3Jk

{
  "title": "Harry Potter and the Philosopher's Stone",
  "authorId": 1,
  "ISBN": "978-0439708180",
  "publicationYear": "1997"
}
```

**Response**:
```json
{
  "success": true,
  "data": {
    "id": 1,
    "title": "Harry Potter and the Philosopher's Stone",
    "isbn": "978-0439708180",
    "publicationYear": "1997"
  }
}
```

#### Get All Books by Author
```bash
GET /api/books?userId=1
```

**Response**:
```json
{
  "success": true,
  "data": {
    "name": "J.K. Rowling",
    "email": "jk.rowling@example.com",
    "id": 1,
    "books": [
      {
        "title": "Harry Potter and the Philosopher's Stone",
        "id": 1,
        "isbn": "978-0439708180",
        "publicationYear": "1997"
      }
    ]
  }
}
```

#### Get Single Book
```bash
GET /api/books/1
```

**Response**:
```json
{
  "success": true,
  "data": {
    "title": "Harry Potter and the Philosopher's Stone",
    "id": 1,
    "isbn": "978-0439708180",
    "publicationYear": "1997"
  }
}
```

#### Update Book
```bash
PUT /api/api/books/1
Content-Type: application/json
Authorization: Basic bGlicmFyaWFuOnBhc3N3b3Jk

{
  "title": "Harry Potter and the Sorcerer's Stone",
  "userId": 1,
  "ISBN": "978-0439708180",
  "publicationYear": "1998"
}
```

**Response**:
```json
{
  "success": true,
  "data": {
    "title": "Harry Potter and the Sorcerer's Stone",
    "id": 1,
    "isbn": "978-0439708180",
    "publicationYear": "1998"
  }
}
```

#### Delete Book
```bash
DELETE /api/api/books/1?userId=1
Authorization: Basic bGlicmFyaWFuOnBhc3N3b3Jk
```

**Response**:
```json
{
  "success": true,
  "data": "Book Deleted"
}
```

## Testing with cURL

### Create an Author
```bash
curl -X POST http://localhost:8080/api/author/create \
  -u librarian:password \
  -H "Content-Type: application/json" \
  -d '{"name":"George Orwell","email":"george@example.com"}'
```

### Create a Book
```bash
curl -X POST http://localhost:8080/api/books/ \
  -u librarian:password \
  -H "Content-Type: application/json" \
  -d '{"title":"1984","authorId":1,"ISBN":"978-0451524935","publicationYear":"1949"}'
```

### Get All Books by Author
```bash
curl http://localhost:8080/api/books?userId=1
```

### Get a Single Book
```bash
curl http://localhost:8080/api/books/1
```

### Update a Book
```bash
curl -X PUT http://localhost:8080/api/api/books/1 \
  -u librarian:password \
  -H "Content-Type: application/json" \
  -d '{"title":"Nineteen Eighty-Four","userId":1,"ISBN":"978-0451524935","publicationYear":"1949"}'
```

### Delete a Book
```bash
curl -X DELETE "http://localhost:8080/api/api/books/1?userId=1" \
  -u librarian:password
```

## Data Validation

### Author Validation
- **Name**: Required, cannot be blank
- **Email**: Required, must be in valid email format

### Book Validation
- **Title**: Required, cannot be blank
- **ISBN**: Required, cannot be blank
- **Author ID**: Must reference an existing author
- **Publication Year**: Optional

## Error Handling

The API returns appropriate HTTP status codes:

- **200 OK**: Successful GET, PUT requests
- **201 Created**: Successful POST requests
- **400 Bad Request**: Validation errors
- **401 Unauthorized**: Missing or invalid credentials
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Server errors

## Database Schema

### Author Table
```sql
CREATE TABLE author (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL
);
```

### Book Table
```sql
CREATE TABLE book (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    isbn VARCHAR(255) NOT NULL,
    publication_year VARCHAR(255),
    author_id BIGINT,
    FOREIGN KEY (author_id) REFERENCES author(id) ON DELETE CASCADE
);
```

## Project Structure

```
src/
├── main/
│   ├── java/com/abiodun/library/
│   │   ├── controllers/          # REST Controllers
│   │   ├── models/                # JPA Entities
│   │   ├── repositories/          # Data Access Layer
│   │   ├── requests/              # Request DTOs
│   │   ├── responses/             # Response DTOs
│   │   ├── security/              # Security Configuration
│   │   ├── srvices/               # Business Logic
│   │   │   ├── abstracts/         # Service Interfaces
│   │   │   └── implementations/   # Service Implementations
│   │   ├── error/                 # Exception Handling
│   │   └── LibraryApplication.java
│   └── resources/
│       └── application.properties
└── test/                          # Test Classes
```

## Design Decisions

1. **One-to-Many Relationship**: Implemented bidirectional relationship with cascade operations
2. **DTOs**: Used separate request/response objects for clean API contracts
3. **Service Layer**: Separated business logic from controllers
4. **Validation**: Applied both at entity level and service level
5. **Security**: Basic authentication sufficient for demo purposes
6. **In-Memory Database**: H2 for easy setup and testing

## Known Limitations

- The API requires `userId` (authorId) parameter for some operations to maintain author-book relationship integrity
- No pagination implemented for listing books
- No search or filter capabilities
- Basic authentication is not suitable for production use

## Future Enhancements

- Add pagination and sorting
- Implement JWT-based authentication
- Add search and filter endpoints
- Add comprehensive unit and integration tests
- Migrate to PostgreSQL for production
- Add API documentation with Swagger/OpenAPI
- Implement soft delete functionality

## License

This project is created for educational purposes.
