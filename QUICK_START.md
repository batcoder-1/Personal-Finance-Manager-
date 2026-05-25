# Quick Start Guide - Personal Finance Manager

## 🚀 Get Started in 5 Minutes

### 1. Build the Project
```bash
cd personal-finance-manager
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

### 3. Access H2 Console (Optional)
```
URL: http://localhost:8080/h2-console
Username: sa
Password: (leave empty)
JDBC URL: jdbc:h2:mem:testdb
```

## 📋 API Quick Reference

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "SecurePass123",
    "fullName": "John Doe",
    "phoneNumber": "+1234567890"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -c cookies.txt \
  -d '{
    "email": "user@example.com",
    "password": "SecurePass123"
  }'
```

### 3. Get Current User
```bash
curl -X GET http://localhost:8080/api/users/me \
  -b cookies.txt
```

### 4. Get All Categories
```bash
curl -X GET http://localhost:8080/api/categories \
  -b cookies.txt
```

### 5. Create a Transaction
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "amount": 50.00,
    "date": "2024-01-15",
    "description": "Grocery shopping",
    "type": "EXPENSE",
    "categoryId": 1
  }'
```

### 6. Get Transactions (Paginated)
```bash
curl -X GET "http://localhost:8080/api/transactions?page=0&size=10" \
  -b cookies.txt
```

### 7. Create Savings Goal
```bash
curl -X POST http://localhost:8080/api/goals \
  -H "Content-Type: application/json" \
  -b cookies.txt \
  -d '{
    "goalName": "Emergency Fund",
    "targetAmount": 10000.00,
    "targetDate": "2024-12-31"
  }'
```

### 8. Get Monthly Report
```bash
curl -X GET http://localhost:8080/api/reports/monthly/2024/01 \
  -b cookies.txt
```

### 9. Get Yearly Report
```bash
curl -X GET http://localhost:8080/api/reports/yearly/2024 \
  -b cookies.txt
```

### 10. Logout
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -b cookies.txt
```

## 🧪 Run Tests

### All Tests
```bash
mvn test
```

### With Coverage Report
```bash
mvn clean test jacoco:report
# Open: target/site/jacoco/index.html
```

## 📦 Project Structure

```
personal-finance-manager/
├── pom.xml                              # Maven configuration
├── README.md                            # Full documentation
├── PROJECT_SUMMARY.md                   # Implementation details
├── QUICK_START.md                       # This file
└── src/
    ├── main/
    │   ├── java/com/financemanager/
    │   │   ├── controller/              # REST APIs
    │   │   ├── service/                 # Business logic
    │   │   ├── repository/              # Database access
    │   │   ├── entity/                  # Database entities
    │   │   ├── dto/                     # Request/Response DTOs
    │   │   ├── security/                # Security utilities
    │   │   ├── config/                  # Configuration classes
    │   │   ├── exception/               # Error handling
    │   │   ├── util/                    # Utilities
    │   │   └── PersonalFinanceManagerApplication.java
    │   └── resources/
    │       └── application.properties    # Configuration
    └── test/
        └── java/com/financemanager/
            ├── service/                 # Service tests
            └── controller/              # Controller tests
```

## 🔐 Default Categories (Pre-loaded)

### Income
- Salary

### Expenses
- Food
- Rent
- Transportation
- Entertainment
- Healthcare
- Utilities

## 📊 What You Can Do

✅ **Register & Login** - Create accounts with email/password
✅ **Track Transactions** - Record income and expenses
✅ **Categorize Spending** - Use default or custom categories
✅ **Set Financial Goals** - Track savings progress
✅ **View Reports** - Monthly and yearly analytics
✅ **Pagination** - Browse large lists efficiently
✅ **Filtering** - Filter by date, category
✅ **Sorting** - Sort by most recent first

## 🔧 Troubleshooting

### Port 8080 Already in Use
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9

# Or use a different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Tests Failing
```bash
# Clean everything and rebuild
mvn clean install

# Run specific test
mvn test -Dtest=AuthServiceTest
```

### Can't Connect to H2 Console
- Ensure application is running
- Check connection string: `jdbc:h2:mem:testdb`
- Verify username is `sa` (password is empty)

## 📚 Important Endpoints to Test

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/auth/register` | Create new user |
| POST | `/api/auth/login` | Authenticate user |
| POST | `/api/auth/logout` | Logout user |
| GET | `/api/users/me` | Get current user |
| GET | `/api/categories` | List categories |
| POST | `/api/categories` | Create custom category |
| POST | `/api/transactions` | Add transaction |
| GET | `/api/transactions` | List transactions |
| PUT | `/api/transactions/{id}` | Update transaction |
| DELETE | `/api/transactions/{id}` | Delete transaction |
| POST | `/api/goals` | Create savings goal |
| GET | `/api/goals` | List goals |
| GET | `/api/reports/monthly/{year}/{month}` | Monthly report |
| GET | `/api/reports/yearly/{year}` | Yearly report |

## 🎯 Next Steps

1. **Explore the APIs** using the curl examples above
2. **Read the README.md** for comprehensive documentation
3. **Check PROJECT_SUMMARY.md** for architecture details
4. **Run the tests** to verify everything works
5. **Deploy to production** using Render or your preferred platform

## 🚢 Deploy to Production

### Option 1: Render (Recommended)
1. Push code to GitHub
2. Create new Web Service on Render
3. Connect repository
4. Set build command: `mvn clean package`
5. Set start command: `java -jar target/personal-finance-manager-1.0.0.jar`

### Option 2: Docker
```bash
docker build -t personal-finance-manager .
docker run -p 8080:8080 personal-finance-manager
```

### Option 3: JAR File
```bash
mvn clean package
java -jar target/personal-finance-manager-1.0.0.jar
```

## 💡 Tips

- Use `cookies.txt` to save session between requests
- Check `application.properties` for configuration options
- Enable debug logging: set `logging.level.com.financemanager=DEBUG`
- Default categories are created automatically on startup
- All timestamps are in ISO 8601 format

## 📞 Support

For detailed documentation, see:
- **README.md** - Full API documentation
- **PROJECT_SUMMARY.md** - Architecture & implementation details
- Code comments - Technical details in source files

---

**Happy Financial Management! 💰**
