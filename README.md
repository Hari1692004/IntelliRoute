# IntelliRoute - AI-Powered Internal Support Ticket Router

IntelliRoute is an intelligent internal support ticket routing system that uses AI to automatically categorize and route support tickets to the most appropriate department or agent based on the ticket content, priority, and agent availability.

## Features

- **AI-Powered Routing**: Automatically categorizes and routes tickets using NLP
- **Load Balancing**: Distributes tickets evenly among available agents
- **Priority Handling**: Ensures high-priority tickets get immediate attention
- **Comprehensive API**: RESTful API with OpenAPI documentation
- **Rate Limiting**: Configurable rate limiting to prevent abuse
- **JWT Authentication**: Secure authentication using JWT tokens
- **Modular Architecture**: Clean, maintainable codebase with clear separation of concerns

## Tech Stack

- **Backend**: Java 17, Spring Boot 3.x
- **AI/ML**: Deep Java Library (DJL) with HuggingFace Transformers
- **Database**: PostgreSQL with Hibernate/JPA
- **API Documentation**: SpringDoc OpenAPI 3.0
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito, TestContainers

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 13+
- Docker (for running tests with TestContainers)

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-org/intelliroute.git
   cd intelliroute
   ```

2. Configure the application:
   Copy `application-example.properties` to `application.properties` and update the values as needed.

3. Build the application:
   ```bash
   mvn clean install
   ```

4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

5. Access the API documentation at: http://localhost:8080/swagger-ui.html

## API Documentation

The API is documented using OpenAPI 3.0. You can access the interactive documentation at:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

### Rate Limiting

The API implements rate limiting to ensure fair usage and prevent abuse. The following rate limits are applied:

| Endpoint Type   | Limit (req/min) | Scope    |
|-----------------|-----------------|----------|
| Public          | 1000            | Per IP   |
| Authenticated   | 5000            | Per User |
| Authentication  | 10              | Per IP   |
| Admin           | 1000            | Per User |

Rate limit headers are included in all responses:
- `X-Rate-Limit-Limit`: Total requests allowed in window
- `X-Rate-Limit-Remaining`: Remaining requests in window
- `X-Rate-Limit-Tier`: Rate limit tier for the endpoint
- `X-Rate-Limit-Retry-After-Seconds`: Seconds until limit resets (when exceeded)

### Authentication

The API uses JWT (JSON Web Tokens) for authentication. To authenticate:

1. Obtain a token by calling the `/api/v1/auth/login` endpoint with valid credentials
2. Include the token in the `Authorization` header of subsequent requests:
   ```
   Authorization: Bearer your.jwt.token.here
   ```

## Project Structure

```
intelliroute/
├── intelliroute-common/         # Common DTOs and utilities
├── intelliroute-ticket-service/ # Main ticket routing service
│   ├── src/main/java/com/intelliroute/ticket/
│   │   ├── config/             # Configuration classes
│   │   ├── controller/         # REST controllers
│   │   ├── dto/                # Data Transfer Objects
│   │   ├── exception/          # Custom exceptions
│   │   ├── filter/             # HTTP filters
│   │   ├── model/              # Entity classes
│   │   ├── repository/         # Data access layer
│   │   ├── security/           # Security configuration
│   │   └── service/            # Business logic
│   └── src/main/resources/     # Configuration files
└── README.md                   # This file
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support

For support, please open an issue in the GitHub repository or contact support@intelliroute.example.com.
