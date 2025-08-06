# System Architecture

## Overview

The Banking Microservices application follows a modern microservices architecture pattern with service discovery, API gateway, and distributed configuration management.

## Architecture Diagram

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Web Client    │    │   Mobile App     │    │  Third Party    │
│                 │    │                  │    │   Services      │
└─────────┬───────┘    └────────┬─────────┘    └─────────┬───────┘
          │                     │                        │
          └─────────────────────┼────────────────────────┘
                                │
                    ┌───────────▼───────────┐
                    │     API Gateway       │
                    │     (Port 8080)       │
                    │  - Load Balancing     │
                    │  - Authentication     │
                    │  - Rate Limiting      │
                    └───────────┬───────────┘
                                │
          ┌─────────────────────┼─────────────────────┐
          │                     │                     │
    ┌─────▼─────┐         ┌─────▼─────┐         ┌─────▼─────┐
    │  Eureka   │         │  Config   │         │  Logging  │
    │  Server   │         │  Server   │         │  Service  │
    │(Port 8761)│         │(Port 8888)│         │(Port 8085)│
    └───────────┘         └───────────┘         └───────────┘
          │                     │                     │
          │        Service      │         Centralized │
          │       Discovery     │         Logging &   │
          │                     │         Audit Trail │
          │                     │                     │
    ┌─────┴─────────────────────┴─────────────────────┴─────┐
    │                                                       │
    │              Microservices Layer                      │
    │                                                       │
    ├───────────┬───────────┬───────────┬───────────────────┤
    │   User    │  Account  │Transaction│      Loan         │
    │  Service  │  Service  │  Service  │    Service        │
    │(Port 8081)│(Port 8082)│(Port 8084)│  (Port 8086)      │
    │           │           │           │                   │
    │ ┌───────┐ │ ┌───────┐ │ ┌───────┐ │ ┌───────┐         │
    │ │   H2  │ │ │   H2  │ │ │   H2  │ │ │   H2  │         │
    │ │  DB   │ │ │  DB   │ │ │  DB   │ │ │  DB   │         │
    │ └───────┘ │ └───────┘ │ └───────┘ │ └───────┘         │
    └───────────┴───────────┴───────────┴───────────────────┘
```

## Service Communication

### Synchronous Communication

- **OpenFeign**: Inter-service communication for business operations
- **HTTP/REST**: Standard REST APIs for client-service communication
- **Circuit Breaker**: Resilience patterns for fault tolerance

### Asynchronous Communication

- **Event-driven**: For audit logging and notifications
- **Message Queues**: Future enhancement for transaction processing

## Security Architecture

```
┌─────────────────┐
│   Client Apps   │
└─────────┬───────┘
          │ JWT Token
          ▼
┌─────────────────┐
│   API Gateway   │
│ - Token Validation
│ - Rate Limiting │
└─────────┬───────┘
          │ Forwarded Request
          ▼
┌─────────────────┐
│  Microservices  │
│ - JWT Validation│
│ - Role-based    │
│   Access Control│
└─────────────────┘
```

### Authentication Flow

1. User credentials sent to User Service via Gateway
2. User Service validates credentials and generates JWT
3. JWT token returned to client
4. Client includes JWT in Authorization header for subsequent requests
5. Gateway validates token and forwards to appropriate service
6. Service validates token and processes request

## Data Architecture

### Database Per Service Pattern

Each microservice has its own database:

- **User Service**: User profiles and authentication data
- **Account Service**: Account information and balances
- **Transaction Service**: Transaction records and history
- **Loan Service**: Loan applications and status
- **Logging Service**: Audit logs and system events

### Data Consistency

- **Eventual Consistency**: Between services using events
- **Transactional Consistency**: Within service boundaries
- **Compensating Transactions**: For distributed transaction management

## Infrastructure Components

### Service Discovery (Eureka)

- Service registration and discovery
- Health monitoring and load balancing
- Failover and circuit breaking

### Configuration Management

- Centralized configuration through Config Server
- Environment-specific properties
- Dynamic configuration updates

### API Gateway

- Single entry point for all client requests
- Request routing and load balancing
- Authentication and authorization
- Rate limiting and throttling
- Request/response transformation

## Scalability Patterns

### Horizontal Scaling

- Multiple instances of each service
- Load balancing through Eureka and Gateway
- Stateless service design

### Caching Strategy

- In-memory caching for frequently accessed data
- Redis for distributed caching (future enhancement)
- Database query optimization

### Performance Optimization

- Connection pooling
- Asynchronous processing
- Pagination for large datasets

## Resilience Patterns

### Circuit Breaker

- Prevent cascading failures
- Graceful degradation
- Automatic recovery

### Bulkhead

- Resource isolation
- Thread pool separation
- Database connection isolation

### Timeout and Retry

- Request timeout configuration
- Exponential backoff retry strategy
- Dead letter queue for failed requests

## Monitoring and Observability

### Health Checks

- Spring Boot Actuator endpoints
- Custom health indicators
- Database connectivity checks

### Logging

- Centralized logging service
- Structured logging with correlation IDs
- Log aggregation and analysis

### Metrics (Future Enhancement)

- Micrometer with Prometheus
- Application performance monitoring
- Business metrics tracking

## Deployment Architecture

### Development Environment

- Local deployment with Maven
- H2 in-memory databases
- Embedded servers

### Production Considerations

- Docker containerization
- Kubernetes orchestration
- External databases (PostgreSQL/MySQL)
- Redis for caching
- Load balancers
- Service mesh (Istio/Linkerd)

## Technology Stack

### Core Technologies

- **Java 17**: Programming language
- **Spring Boot 3.3.0**: Application framework
- **Spring Cloud 2023.0.1**: Microservices framework
- **Maven**: Build and dependency management

### Data Layer

- **Spring Data JPA**: Data access layer
- **H2 Database**: Development database
- **Hibernate**: ORM framework

### Security

- **Spring Security**: Authentication and authorization
- **JWT**: Token-based authentication
- **BCrypt**: Password hashing

### Communication

- **OpenFeign**: Service-to-service communication
- **Spring Cloud Gateway**: API gateway
- **Netflix Eureka**: Service discovery

### Documentation

- **OpenAPI/Swagger**: API documentation
- **Spring Boot Actuator**: Monitoring endpoints
