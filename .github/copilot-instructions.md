<!-- Use this file to provide workspace-specific custom instructions to Copilot. For more details, visit https://code.visualstudio.com/docs/copilot/copilot-customization#_use-a-githubcopilotinstructionsmd-file -->

# Banking Microservices Application

This is a Spring Boot microservices-based banking application. When working on this project:

1. **Architecture**: This follows microservices patterns with service discovery, API gateway, and distributed configuration
2. **Spring Boot Version**: Use Spring Boot 3.3.0 and Spring Cloud 2023.0.1
3. **Java Version**: Target Java 17
4. **Database**: Use H2 for development, but structure for easy migration to production databases
5. **Security**: Implement proper authentication and authorization between services
6. **Communication**: Use OpenFeign for inter-service communication
7. **Error Handling**: Implement proper exception handling and circuit breakers
8. **Documentation**: Use OpenAPI/Swagger for API documentation
9. **Testing**: Include unit tests and integration tests for each service
10. **Configuration**: Use externalized configuration through Config Server

When suggesting code changes:

- Follow Spring Boot best practices
- Use proper package structure
- Implement proper DTOs and entity separation
- Use proper validation annotations
- Follow RESTful API conventions
- Consider transaction boundaries in microservices context
