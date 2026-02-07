# E-Commerce Microservices Demo

## 📋 Overview

This project demonstrates a complete microservices architecture for an e-commerce platform using Spring Boot 3.x and Spring Cloud. The system implements modern microservices patterns including service discovery, configuration management, API gateway, circuit breakers, and distributed data management.

## 🏗️ Architecture

### Microservices Components

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   API Gateway   │    │  Config Server  │    │ Discovery Server│
│     :8080       │    │     :8888       │    │     :8761       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │                       │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│ Product Service │    │  User Service   │    │  Future Services │
│     :8081       │    │     :8082       │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Service Descriptions

#### 1. **API Gateway** (Port: 8080)
- **Technology**: Spring Cloud Gateway, WebFlux
- **Purpose**: Single entry point for all client requests
- **Features**:
  - Request routing and load balancing
  - Rate limiting and circuit breaking
  - Request/response transformation
  - Swagger documentation aggregation
  - Security filters

#### 2. **Config Server** (Port: 8888)
- **Technology**: Spring Cloud Config Server
- **Purpose**: Centralized configuration management
- **Features**:
  - Version-controlled configuration
  - Environment-specific configs
  - Dynamic configuration updates
  - Git backend support

#### 3. **Discovery Server** (Port: 8761)
- **Technology**: Eureka Server
- **Purpose**: Service registration and discovery
- **Features**:
  - Automatic service registration
  - Health monitoring
  - Load balancing support
  - Service metadata management

#### 4. **Product Service** (Port: 8081)
- **Technology**: Spring Boot Web, JPA, H2
- **Purpose**: Product catalog management
- **Features**:
  - CRUD operations for products
  - Advanced filtering and search
  - Caching with Redis
  - Bulk operations
  - Audit logging
  - Stock management
  - Category statistics

#### 5. **User Service** (Port: 8082)
- **Technology**: Spring Boot Web, JPA, H2
- **Purpose**: User management and authentication
- **Features**:
  - User registration and authentication
  - Profile management
  - Role-based access control
  - JWT token management

## 🛠️ Technology Stack

### Core Technologies
- **Java**: 17
- **Spring Boot**: 3.x (various versions across services)
- **Spring Cloud**: 2022.0.4 - 2025.0.1
- **Maven**: Multi-module project structure

### Key Dependencies
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Configuration**: Spring Cloud Config
- **Circuit Breaker**: Resilience4J
- **Database**: H2 (in-memory)
- **Caching**: Spring Cache
- **Documentation**: SpringDoc OpenAPI 3
- **Monitoring**: Spring Boot Actuator
- **Utilities**: Lombok, ModelMapper

### Development Tools
- **Build Tool**: Maven
- **Java Version**: OpenJDK 17
- **IDE Support**: IntelliJ IDEA

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Git (for Config Server)

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd E-comers
   ```

2. **Build all services**
   ```bash
   mvn clean install
   ```

3. **Start services in order**:

   **a. Discovery Server**
   ```bash
   cd Discovery-Serve
   mvn spring-boot:run
   ```

   **b. Config Server**
   ```bash
   cd Config-Server
   mvn spring-boot:run
   ```

   **c. Product Service**
   ```bash
   cd Product-Service
   mvn spring-boot:run
   ```

   **d. User Service**
   ```bash
   cd User-Service
   mvn spring-boot:run
   ```

   **e. API Gateway**
   ```bash
   cd API-Gateway
   mvn spring-boot:run
   ```

### Access Points

Once all services are running:

- **API Gateway**: http://localhost:8080
- **Discovery Dashboard**: http://localhost:8761
- **Config Server**: http://localhost:8888
- **Product Service**: http://localhost:8081
- **User Service**: http://localhost:8082

### API Documentation

- **Gateway Swagger**: http://localhost:8080/swagger-ui.html
- **Product Service API**: http://localhost:8080/product-service/swagger-ui.html
- **User Service API**: http://localhost:8080/user-service/swagger-ui.html

## 📊 Service Endpoints

### API Gateway Routes

| Path | Service | Description |
|------|---------|-------------|
| `/api/product/**` | Product Service | Product management endpoints |
| `/api/user/**` | User Service | User management endpoints |
| `/actuator/**` | All Services | Health and metrics |

### Product Service Endpoints

- `GET /api/product/products` - Get all products
- `GET /api/product/products/{id}` - Get product by ID
- `POST /api/product/products` - Create new product
- `PUT /api/product/products/{id}` - Update product
- `DELETE /api/product/products/{id}` - Delete product
- `GET /api/product/products/filter` - Filter products
- `POST /api/product/products/bulk` - Bulk operations
- `GET /api/product/products/stats` - Product statistics

### User Service Endpoints

- `GET /api/user/users` - Get all users
- `GET /api/user/users/{id}` - Get user by ID
- `POST /api/user/users` - Create new user
- `PUT /api/user/users/{id}` - Update user
- `DELETE /api/user/users/{id}` - Delete user

## 🔧 Configuration

### Application Properties

Each service can be configured using:

- **application.yml** - Default configuration
- **application-{profile}.yml** - Environment-specific
- **Bootstrap configuration** from Config Server

### Environment Variables

Key environment variables:

```bash
# Server ports
SERVER_PORT=8080

# Database
SPRING_DATASOURCE_URL=jdbc:h2:mem:testdb
SPRING_H2_CONSOLE_ENABLED=true

# Eureka
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://localhost:8761/eureka

# Config Server
SPRING_CLOUD_CONFIG_URI=http://localhost:8888
```

## 🧪 Testing

### Running Tests

```bash
# Test all modules
mvn test

# Test specific service
cd Product-Service
mvn test
```

### Test Coverage

- Unit tests for business logic
- Integration tests for repositories
- API endpoint tests
- Circuit breaker tests

## 📈 Monitoring & Observability

### Health Checks

All services expose health endpoints:

- `GET /actuator/health` - Service health status
- `GET /actuator/info` - Service information
- `GET /actuator/metrics` - Application metrics

### Service Discovery Dashboard

Visit http://localhost:8761 to view:
- Registered services
- Service instances
- Health status

## 🔒 Security Features

### Authentication & Authorization

- JWT-based authentication
- Role-based access control
- API Gateway security filters
- Service-to-service authentication

### Security Best Practices

- Input validation
- SQL injection prevention
- XSS protection
- CORS configuration

## 🚨 Circuit Breaker & Resilience

### Resilience4J Implementation

- **Circuit Breaker**: Prevents cascading failures
- **Retry**: Automatic retry for transient failures
- **Rate Limiter**: Controls request rates
- **Bulkhead**: Isolates resource pools

### Fallback Mechanisms

- Graceful degradation
- Default responses
- Alternative service endpoints

## 🔄 CI/CD Pipeline

### Build Process

```yaml
# Example GitHub Actions workflow
name: Build and Test
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Build with Maven
        run: mvn clean install
```

## 🐳 Docker Support

### Containerization

Each service can be containerized:

```dockerfile
# Example Dockerfile for Product Service
FROM openjdk:17-jdk-slim
COPY target/Product-Service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Docker Compose

```yaml
version: '3.8'
services:
  discovery-server:
    build: ./Discovery-Serve
    ports:
      - "8761:8761"
  
  config-server:
    build: ./Config-Server
    ports:
      - "8888:8888"
  
  product-service:
    build: ./Product-Service
    ports:
      - "8081:8081"
    depends_on:
      - discovery-server
      - config-server
```

## 🛠️ Development Guidelines

### Code Standards

- Follow Java coding conventions
- Use Lombok for boilerplate reduction
- Implement proper exception handling
- Write comprehensive unit tests

### Best Practices

- **Single Responsibility**: Each service has one clear purpose
- **Loose Coupling**: Services communicate via APIs
- **High Cohesion**: Related functionality grouped together
- **Fail Fast**: Early validation and error handling

## 🔍 Troubleshooting

### Common Issues

1. **Service Registration Failed**
   - Check Eureka server is running
   - Verify network connectivity
   - Check service configuration

2. **Configuration Not Loading**
   - Verify Config Server is accessible
   - Check Git repository configuration
   - Validate YAML syntax

3. **Circuit Breaker Tripping**
   - Check downstream service health
   - Adjust timeout configurations
   - Review error rates

### Debugging Tips

- Enable debug logging: `logging.level.root=DEBUG`
- Check service logs in `/logs` directory
- Use Actuator endpoints for diagnostics
- Monitor Eureka dashboard

## 📚 Additional Resources

### Documentation
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Eureka Documentation](https://github.com/Netflix/eureka)

### Tutorials
- Microservices with Spring Boot
- Spring Cloud Gateway patterns
- Resilience4J circuit breakers

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For questions or support:
- Create an issue in the repository
- Check the troubleshooting section
- Review the documentation

---

**Note**: This is a demo project for educational purposes. For production use, consider additional security measures, monitoring, and scalability improvements.