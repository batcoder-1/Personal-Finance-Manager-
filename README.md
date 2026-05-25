# Personal Finance Manager - Backend API

A production-quality Personal Finance Manager REST API built with Spring Boot 3.x, featuring session-based authentication, transaction management, savings goals tracking, and comprehensive financial analytics.

## Features

- **Authentication System** - Session-based authentication with secure cookies
- **Transaction Management** - Track income and expenses with categories
- **Category Management** - Default and custom categories for expenses and income
- **Savings Goals** - Set and track financial goals with progress calculation
- **Financial Reports** - Monthly and yearly financial analytics
- **Role-Based Access Control** - Secure endpoints with Spring Security
- **Input Validation** - Comprehensive validation with meaningful error messages
- **Global Exception Handling** - Standardized error responses
- **Pagination & Sorting** - Support for paginated and sorted results
- **Production-Ready Code** - Clean architecture, logging, and best practices

## Technology Stack

- **Java 17** - Latest LTS version
- **Spring Boot 3.2.0** - Modern Spring framework
- **Spring Security** - Session-based authentication
- **Spring Data JPA** - ORM and database access
- **H2 Database** - Embedded database (easily replaceable)
- **Maven** - Build and dependency management
- **JUnit 5** - Unit testing framework
- **Mockito** - Mocking framework
- **Lombok** - Boilerplate code reduction
- **Jakarta Servlet API** - Servlet support

## Project Structure

```
src/main/java/com/financemanager/
├── controller/          # REST API controllers
├── service/             # Business logic layer
├── repository/          # Data access layer (JPA)
├── entity/              # JPA entities
├── dto/                 # Data transfer objects
├── security/            # Security utilities
├── config/              # Configuration classes
├── exception/           # Custom exceptions & global handler
├── util/                # Utility classes
└── PersonalFinanceManagerApplication.java

src/main/resources/
└── application.properties    # Application configuration

src/test/java/com/financemanager/
├── service/             # Service layer tests
└── controller/          # Controller tests
```

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Git

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd personal-finance-manager
```

2. **Build the project**
```bash
mvn clean install
```

3. **Run the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Database

The project uses H2 embedded database by default. Access the H2 console at:
```
http://localhost:8080/h2-console
```

Default credentials:
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## API Documentation

### Authentication Endpoints

#### 1. Register User
```
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123",
  "fullName": "John Doe",
  "phoneNumber": "+1234567890"
}

Response: 201 Created
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "phoneNumber": "+1234567890",
    "active": true,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
}
```

#### 2. Login User
```
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123"
}

Response: 200 OK
{
  "success": true,
  "message": "User logged in successfully",
  "data": { ... user data ... }
}
```

#### 3. Logout User
```
POST /api/auth/logout

Response: 200 OK
{
  "success": true,
  "message": "User logged out successfully"
}
```

### User Endpoints

#### Get Current User
```
GET /api/users/me

Response: 200 OK
{
  "success": true,
  "message": "User information retrieved successfully",
  "data": { ... user data ... }
}
```

### Category Endpoints

#### Get All Categories
```
GET /api/categories

Response: 200 OK
{
  "success": true,
  "message": "Categories retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Salary",
      "type": "INCOME",
      "isCustom": false,
      "createdAt": "2024-01-15T10:30:00"
    }
  ]
}
```

#### Get Categories by Type
```
GET /api/categories?type=EXPENSE

Response: 200 OK
```

#### Create Custom Category
```
POST /api/categories
Content-Type: application/json

{
  "name": "Groceries",
  "type": "EXPENSE"
}

Response: 201 Created
```

#### Delete Category
```
DELETE /api/categories/{name}

Response: 200 OK
```

**Constraints:**
- Cannot delete default categories
- Cannot delete categories with existing transactions

### Transaction Endpoints

#### Create Transaction
```
POST /api/transactions
Content-Type: application/json

{
  "amount": 50.00,
  "date": "2024-01-15",
  "description": "Grocery shopping",
  "type": "EXPENSE",
  "categoryId": 1
}

Response: 201 Created
{
  "success": true,
  "data": {
    "id": 1,
    "amount": 50.00,
    "date": "2024-01-15",
    "description": "Grocery shopping",
    "type": "EXPENSE",
    "categoryId": 1,
    "categoryName": "Food",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
}
```

#### Get All Transactions (Paginated)
```
GET /api/transactions?page=0&size=10

Response: 200 OK
{
  "success": true,
  "data": {
    "content": [ ... transactions ... ],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 25,
    "totalPages": 3,
    "isLast": false,
    "isFirst": true
  }
}
```

#### Filter by Date Range
```
GET /api/transactions?startDate=2024-01-01&endDate=2024-01-31&page=0&size=10

Response: 200 OK
```

#### Filter by Category
```
GET /api/transactions?categoryId=1&page=0&size=10

Response: 200 OK
```

#### Get Transaction by ID
```
GET /api/transactions/{id}

Response: 200 OK
```

#### Update Transaction
```
PUT /api/transactions/{id}
Content-Type: application/json

{
  "amount": 75.00,
  "date": "2024-01-15",
  "description": "Updated shopping",
  "type": "EXPENSE",
  "categoryId": 1
}

Response: 200 OK
```

**Constraints:**
- Amount must be positive
- Date cannot be in the future
- Date cannot be updated after creation

#### Delete Transaction
```
DELETE /api/transactions/{id}

Response: 200 OK
```

### Savings Goals Endpoints

#### Create Savings Goal
```
POST /api/goals
Content-Type: application/json

{
  "goalName": "Emergency Fund",
  "targetAmount": 10000.00,
  "targetDate": "2024-12-31",
  "startDate": "2024-01-15"
}

Response: 201 Created
{
  "success": true,
  "data": {
    "id": 1,
    "goalName": "Emergency Fund",
    "targetAmount": 10000.00,
    "targetDate": "2024-12-31",
    "startDate": "2024-01-15",
    "currentProgress": 5000.00,
    "remainingAmount": 5000.00,
    "progressPercentage": 50.0,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  }
}
```

#### Get All Goals
```
GET /api/goals

Response: 200 OK
```

#### Get Goal by ID with Progress
```
GET /api/goals/{id}

Response: 200 OK
```

#### Update Goal
```
PUT /api/goals/{id}
Content-Type: application/json

{
  "goalName": "Updated Goal",
  "targetAmount": 15000.00,
  "targetDate": "2024-12-31"
}

Response: 200 OK
```

#### Delete Goal
```
DELETE /api/goals/{id}

Response: 200 OK
```

**Progress Calculation:**
```
currentProgress = totalIncome - totalExpenses (since goal start date)
remainingAmount = targetAmount - currentProgress
progressPercentage = (currentProgress / targetAmount) * 100
```

### Reports Endpoints

#### Monthly Report
```
GET /api/reports/monthly/{year}/{month}

Example: GET /api/reports/monthly/2024/01

Response: 200 OK
{
  "success": true,
  "data": {
    "year": 2024,
    "month": 1,
    "totalIncome": 5000.00,
    "totalExpense": 2000.00,
    "netSavings": 3000.00,
    "incomeByCategory": {
      "Salary": 5000.00
    },
    "expenseByCategory": {
      "Food": 500.00,
      "Rent": 1200.00,
      "Transportation": 300.00
    },
    "generatedAt": "2024-01-15T10:30:00"
  }
}
```

#### Yearly Report
```
GET /api/reports/yearly/{year}

Example: GET /api/reports/yearly/2024

Response: 200 OK
{
  "success": true,
  "data": {
    "year": 2024,
    "totalIncome": 60000.00,
    "totalExpense": 24000.00,
    "netSavings": 36000.00,
    "incomeByCategory": { ... },
    "expenseByCategory": { ... },
    "generatedAt": "2024-01-15T10:30:00"
  }
}
```

## HTTP Status Codes

- **200 OK** - Successful GET, PUT, DELETE
- **201 Created** - Successful POST (resource created)
- **400 Bad Request** - Invalid input data or validation error
- **401 Unauthorized** - Missing or invalid authentication
- **403 Forbidden** - User doesn't have permission to access resource
- **404 Not Found** - Resource not found
- **409 Conflict** - Resource already exists (duplicate)
- **500 Internal Server Error** - Unexpected server error (should not occur)

## Error Response Format

All error responses follow this format:

```json
{
  "success": false,
  "message": "Error description",
  "timestamp": "2024-01-15T10:30:00"
}
```

Validation errors include field details:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Email should be valid",
    "password": "Password must be at least 8 characters long"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

## Authentication Flow

### Session-Based Authentication

1. **User Registration**
   - Register with email, password, full name, and phone number
   - Password is encrypted using BCrypt
   - User account is created and activated

2. **User Login**
   - Login with email and password
   - Spring Security authenticates credentials
   - Session cookie is created and stored in browser
   - Session ID is used for subsequent authenticated requests

3. **Protected Routes**
   - All `/api/**` routes except login/register require authentication
   - Session cookie is automatically sent with each request
   - Server validates session before processing request

4. **Logout**
   - Session is invalidated
   - Security context is cleared
   - User must login again to access protected routes

### Security Features

- **BCrypt Password Encoding** - Secure password hashing
- **Session Management** - Secure session creation and management
- **CSRF Protection** - Disabled for API (APIs use session-based auth)
- **Secure Cookies** - HTTPOnly and Secure flags enabled
- **Authorization** - Role-based access control (USER role)
- **Data Isolation** - Users can only access their own data

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AuthServiceTest
```

### Run Tests with Coverage Report
```bash
mvn clean test jacoco:report
```

Coverage report is generated in `target/site/jacoco/index.html`

### Test Coverage Goals

- Service Layer: >80% coverage
- Controller Layer: >80% coverage
- Repository Layer: Minimal mocking (integration tests preferred)

## Default Categories

### Income Categories
- Salary

### Expense Categories
- Food
- Rent
- Transportation
- Entertainment
- Healthcare
- Utilities

These default categories are seeded on application startup and cannot be deleted.

## Configuration

Edit `src/main/resources/application.properties` to customize:

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop

# Session
server.servlet.session.timeout=30m

# Logging
logging.level.com.financemanager=DEBUG
```

## Deployment Instructions

### Prerequisites for Production
- Java 17+ runtime
- PostgreSQL or MySQL database
- Docker (optional)

### Build for Production
```bash
# Clean build with tests
mvn clean package

# Create production-ready JAR
mvn clean package -DskipTests
```

JAR file is created at: `target/personal-finance-manager-1.0.0.jar`

### Deploy to Render

1. **Create Render Account**
   - Visit https://render.com
   - Sign up for free account

2. **Connect GitHub Repository**
   - Push code to GitHub
   - Connect Render to GitHub repository

3. **Create Web Service**
   - New → Web Service
   - Select repository
   - Choose Build command: `mvn clean package`
   - Choose Start command: `java -jar target/personal-finance-manager-1.0.0.jar`

4. **Configure Environment**
   - Add environment variables:
     ```
     DATABASE_URL=<PostgreSQL connection string>
     PORT=<rendered port>
     ENVIRONMENT=production
     ```

5. **Configure Database**
   - Add PostgreSQL database add-on
   - Update `application.properties` with database connection

6. **Deploy**
   - Click Deploy
   - Render will build and deploy automatically

### Docker Deployment

Create `Dockerfile`:
```dockerfile
FROM openjdk:17-alpine
WORKDIR /app
COPY target/personal-finance-manager-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
```

Build and run:
```bash
docker build -t personal-finance-manager .
docker run -p 8080:8080 personal-finance-manager
```

## Database Migration to PostgreSQL

For production PostgreSQL instead of H2:

1. Add PostgreSQL dependency in `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_db
spring.datasource.username=postgres
spring.datasource.password=password
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

3. Rebuild and deploy

## Troubleshooting

### Port Already in Use
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9
```

### H2 Console Not Loading
- Ensure `spring.h2.console.enabled=true`
- Access at `http://localhost:8080/h2-console`
- Check JDBC URL matches configuration

### Session Not Persisting
- Restart browser or clear cookies
- Check secure and httpOnly flags in application.properties
- Verify session timeout configuration

### Tests Failing
- Ensure Maven and Java 17 are properly installed
- Clear Maven cache: `mvn clean`
- Check test database is available

## Best Practices Implemented

✅ **Clean Architecture** - Separation of concerns (controller → service → repository)
✅ **SOLID Principles** - Single responsibility, dependency injection
✅ **Error Handling** - Global exception handler with meaningful messages
✅ **Validation** - Input validation at DTO level
✅ **Security** - BCrypt, session management, authorization
✅ **Logging** - Comprehensive debug and info logging
✅ **Testing** - Unit tests with Mockito, controller tests with MockMvc
✅ **Documentation** - Code comments, API documentation, README
✅ **Pagination** - Support for large datasets
✅ **Performance** - Lazy loading, query optimization
✅ **Immutability** - Proper use of DTOs vs entities
✅ **Consistency** - Standardized response format across all endpoints

## Future Enhancements

- JWT token-based authentication
- Multi-currency support
- Recurring transactions
- Budget alerts and notifications
- Data export (Excel, PDF)
- Advanced filtering and search
- Mobile app integration
- Email notifications
- Two-factor authentication
- Batch transaction import

## License

MIT License - See LICENSE file for details

## Support

For issues, questions, or suggestions:
1. Check the troubleshooting section
2. Review error logs for details
3. Check API documentation
4. Open an issue with detailed information

## Author

Personal Finance Manager - Enterprise Edition
Built with ❤️ using Spring Boot
