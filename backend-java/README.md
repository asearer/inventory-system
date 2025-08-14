# Java Backend - Inventory Management System

A comprehensive Spring Boot-based REST API for the Inventory Management System.

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 15+
- Docker (optional)

### Running Locally

1. **Clone and navigate**
   ```bash
   cd inventory-system/backend-java
   ```

2. **Set up database**
   - Ensure PostgreSQL is running
   - Database should already be initialized with the schema from `/database/init.sql`

3. **Configure application**
   ```bash
   # Copy and edit application properties if needed
   cp src/main/resources/application.yml src/main/resources/application-local.yml
   ```

4. **Run with Maven**
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Or build and run JAR**
   ```bash
   ./mvnw clean package
   java -jar target/inventory-system.jar
   ```

6. **Access the application**
   - API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - Health Check: http://localhost:8080/actuator/health

## 🐳 Docker Deployment

### Build Docker Image
```bash
docker build -t inventory-backend-java .
```

### Run with Docker
```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/inventory_db \
  -e SPRING_DATASOURCE_USERNAME=inventory_user \
  -e SPRING_DATASOURCE_PASSWORD=inventory_pass \
  inventory-backend-java
```

### Use with Docker Compose
```bash
# From project root
docker-compose --profile java up -d
```
This runs the Java backend on port 8081 (to avoid conflicts with Go backend)

## 🏗️ Architecture

### Project Structure
```
src/main/java/com/inventory/
├── InventoryApplication.java     # Main Spring Boot application
├── config/                       # Configuration classes
├── controller/                   # REST controllers
├── dto/                         # Data Transfer Objects
├── exception/                   # Custom exceptions and handlers
├── mapper/                      # Entity-DTO mappers
├── model/                       # JPA entities
├── repository/                  # Data access layer
├── security/                    # Security configuration
├── service/                     # Business logic layer
└── util/                        # Utility classes

src/main/resources/
├── application.yml              # Application configuration
├── application-dev.yml          # Development profile
├── application-prod.yml         # Production profile
└── db/migration/               # Flyway migrations (optional)
```

### Key Components

#### Models (JPA Entities)
- `Product` - Product catalog with full business logic
- `Category` - Product categories
- `Supplier` - Supplier information
- `Location` - Warehouse/store locations
- `Inventory` - Stock levels by location
- `StockMovement` - Inventory movement audit trail
- `PurchaseOrder` - Purchase order management
- `User` - System users with roles

#### Repositories
- Spring Data JPA repositories with custom queries
- Specifications for dynamic filtering
- Pagination and sorting support
- Custom native queries for complex operations

#### Services
- Business logic layer with transaction management
- Input validation and business rules
- Exception handling
- Event publishing for audit trails

#### Controllers
- RESTful API endpoints
- OpenAPI/Swagger documentation
- Request/response validation
- Security annotations

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `dev` |
| `DB_URL` | Database URL | `jdbc:postgresql://localhost:5432/inventory_db` |
| `DB_USERNAME` | Database username | `inventory_user` |
| `DB_PASSWORD` | Database password | `inventory_pass` |
| `JWT_SECRET` | JWT signing key | `dev-secret-key` |
| `JWT_EXPIRATION` | JWT expiration (seconds) | `86400` |
| `SERVER_PORT` | Server port | `8080` |
| `CORS_ALLOWED_ORIGINS` | CORS allowed origins | `http://localhost:3000` |

### Profiles

#### Development (`dev`)
- H2 console enabled for testing
- Detailed SQL logging
- Relaxed security settings
- Debug logging enabled

#### Production (`prod`)
- Optimized database connection pooling
- Error logging only
- Strict security settings
- Health checks enabled

#### Test (`test`)
- In-memory H2 database
- Test-specific configurations
- Mock external services

## 🔐 Security

### Authentication
- JWT-based authentication
- Token expiration and refresh
- Role-based access control (RBAC)

### Authorization Roles
- `ADMIN` - Full system access
- `MANAGER` - Inventory and order management
- `USER` - Basic inventory operations
- `READONLY` - Read-only access

### Security Features
- Password encryption (BCrypt)
- CORS protection
- SQL injection prevention
- XSS protection
- CSRF protection (for forms)

## 📋 API Endpoints

### Products
- `GET /api/v1/products` - List all products (paginated)
- `GET /api/v1/products/{id}` - Get product by ID
- `GET /api/v1/products/sku/{sku}` - Get product by SKU
- `POST /api/v1/products` - Create new product
- `PUT /api/v1/products/{id}` - Update product
- `DELETE /api/v1/products/{id}` - Delete product (soft delete)
- `GET /api/v1/products/search` - Search products
- `GET /api/v1/products/low-stock` - Get low stock products

### Categories
- `GET /api/v1/categories` - List categories
- `POST /api/v1/categories` - Create category
- `PUT /api/v1/categories/{id}` - Update category
- `DELETE /api/v1/categories/{id}` - Delete category

### Suppliers
- `GET /api/v1/suppliers` - List suppliers
- `POST /api/v1/suppliers` - Create supplier
- `PUT /api/v1/suppliers/{id}` - Update supplier
- `DELETE /api/v1/suppliers/{id}` - Delete supplier

### Inventory
- `GET /api/v1/inventory` - Get inventory levels
- `POST /api/v1/inventory/adjust` - Adjust stock levels
- `POST /api/v1/inventory/transfer` - Transfer stock between locations
- `GET /api/v1/inventory/movements` - Get stock movement history

### Authentication
- `POST /api/v1/auth/login` - User login
- `POST /api/v1/auth/register` - User registration
- `POST /api/v1/auth/refresh` - Refresh JWT token
- `POST /api/v1/auth/logout` - User logout

## 🧪 Testing

### Unit Tests
```bash
./mvnw test
```

### Integration Tests
```bash
./mvnw verify
```

### Test Coverage
```bash
./mvnw jacoco:report
# View coverage at target/site/jacoco/index.html
```

### Database Testing
- Uses TestContainers for integration tests
- H2 for unit tests
- Automatic test data cleanup

## 📊 Monitoring & Observability

### Actuator Endpoints
- `/actuator/health` - Application health
- `/actuator/info` - Application info
- `/actuator/metrics` - Application metrics
- `/actuator/prometheus` - Prometheus metrics

### Logging
- Structured JSON logging
- Request/response logging
- Security event logging
- Database query logging (dev mode)

### Metrics
- JVM metrics
- Database connection pool metrics
- HTTP request metrics
- Custom business metrics

## 🔄 Database Migrations

### Flyway Integration
```bash
# Run migrations
./mvnw flyway:migrate

# Check migration status
./mvnw flyway:info

# Baseline existing database
./mvnw flyway:baseline
```

### Migration Files
Place SQL migrations in `src/main/resources/db/migration/`:
```
V1__Initial_schema.sql
V2__Add_barcode_column.sql
V3__Create_audit_tables.sql
```

## 🚀 Performance Optimizations

### Database
- Connection pooling with HikariCP
- Query optimization with proper indexing
- Lazy loading for associations
- Batch processing for bulk operations

### Caching
- Spring Cache abstraction
- Method-level caching
- Cache eviction strategies
- Redis support (optional)

### JVM Tuning
```bash
# Production JVM options
java -XX:+UseG1GC \
     -XX:MaxRAMPercentage=75.0 \
     -XX:+UseContainerSupport \
     -jar inventory-system.jar
```

## 🔧 Development

### Code Style
- Google Java Style Guide
- Checkstyle integration
- SpotBugs for bug detection
- SonarQube integration

### IDE Setup
- Import Maven project
- Enable annotation processing
- Configure code style
- Set up run configurations

### Useful Maven Commands
```bash
# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Package application
./mvnw package

# Run with specific profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Generate documentation
./mvnw javadoc:javadoc
```

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   ```bash
   # Check database is running
   pg_isready -h localhost -p 5432
   
   # Verify credentials
   psql -h localhost -U inventory_user -d inventory_db
   ```

2. **Port Already in Use**
   ```bash
   # Change port in application.yml or use environment variable
   SERVER_PORT=8081 ./mvnw spring-boot:run
   ```

3. **JWT Token Issues**
   ```bash
   # Ensure JWT secret is properly configured
   export JWT_SECRET="your-secret-key-here"
   ```

4. **Memory Issues**
   ```bash
   # Increase heap size
   export MAVEN_OPTS="-Xmx2g"
   ```

### Debug Mode
```bash
# Run in debug mode
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=5005"
```

## 📚 Additional Resources

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Spring Data JPA Guide](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Spring Security Reference](https://docs.spring.io/spring-security/site/docs/current/reference/html5/)
- [OpenAPI 3 Specification](https://swagger.io/specification/)

## 🤝 Contributing

1. Follow the existing code style
2. Add unit tests for new features
3. Update API documentation
4. Ensure all tests pass
5. Submit a pull request

---

**Java Backend for Inventory Management System** - Built with ❤️ using Spring Boot