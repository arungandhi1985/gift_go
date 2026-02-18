# File Processor - Spring Boot Technical Test

## Overview
A Spring Boot REST API that processes a text file containing person records and produces a JSON outcome file.

## Technology Stack
- **Java 17**
- **Spring Boot 3.2.2** (Spring Web, Spring Data JPA, Spring Validation)
- **H2 Database** (in-memory, for request logging)
- **WireMock 3.3.1** (for mocking external IP validation API in tests)
- **JUnit 5 + AssertJ** (testing)
- **Maven** (build tool)

## Project Structure

```
src/main/java/com/giftandgo/fileprocessor/
├── FileProcessorApplication.java          # Spring Boot entry point
├── config/
│   ├── AppConfig.java                     # RestTemplate bean configuration
│   ├── FeatureFlagProperties.java         # Feature flag config properties
│   └── IpValidationProperties.java        # IP blocklist config properties
├── controller/
│   └── FileProcessorController.java       # REST API endpoint
├── dto/
│   ├── EntryRecord.java                   # Parsed input record (Java record)
│   ├── IpApiResponse.java                 # IP API response DTO
│   └── OutcomeRecord.java                 # Output JSON record (Java record)
├── entity/
│   └── RequestLog.java                    # JPA entity for audit logging
├── exception/
│   ├── FileValidationException.java       # File validation errors
│   ├── GlobalExceptionHandler.java        # Centralised error handling
│   └── IpBlockedException.java            # IP block errors (403)
├── repository/
│   └── RequestLogRepository.java          # Spring Data JPA repository
└── service/
    ├── FileParserService.java             # File parsing logic
    ├── FileValidationService.java         # Record validation logic
    ├── IpValidationService.java           # IP validation via ip-api.com
    ├── OutcomeGeneratorService.java       # Entry → Outcome transformation
    └── RequestLoggingService.java         # Database audit logging
```

## Running the Application

```bash
# Build
./mvn clean package

# Run
./mvn spring-boot:run

# Or run the JAR directly
java -jar target/file-processor-0.0.1-SNAPSHOT.jar
```

## API Usage

### Process File (POST /api/v1/process)

```bash
curl -X POST http://localhost:8080/api/v1/process \
  -F "file=@EntryFile.txt" \
  -o OutcomeFile.json
```

### Sample Input (EntryFile.txt)
```
18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1 \n
3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5 \n
1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3
```

### Sample Output (OutcomeFile.json)
```json
[
  {"name": "John Smith", "transport": "Rides A Bike", "topSpeed": 12.1},
  {"name": "Mike Smith", "transport": "Drives an SUV", "topSpeed": 95.5},
  {"name": "Jenny Walters", "transport": "Rides A Scooter", "topSpeed": 15.3}
]
```

## Feature Flags

| Property | Default | Description |
|----------|---------|-------------|
| `app.feature.validation-enabled` | `true` | Toggle file content validation on/off |
| `app.feature.ip-validation-enabled` | `true` | Toggle IP address validation on/off |

To skip validation, set in `application.properties`:
```properties
app.feature.validation-enabled=false
```

Access H2 console at: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:fileprocessordb`
- Username: `sa`

## Testing

```bash
# Run all tests
./mvn test
```

### Test Coverage
- **Unit Tests**: FileParserService, FileValidationService, OutcomeGeneratorService, IpValidationService
- **Integration Tests**: Full REST API test with WireMock mocking ip-api.com
- **Feature Flag Tests**: Verify validation skip behaviour

### WireMock
The integration tests use WireMock to mock the ip-api.com external service, ensuring:
- Tests are deterministic and don't depend on external services
- Different IP scenarios (blocked countries, blocked ISPs) can be tested reliably
- Error scenarios (timeouts, server errors) are covered

## Design Decisions

1. **Java Records for DTOs**: Immutable, concise, and provide equals/hashCode/toString automatically
2. **Constructor Injection**: All dependencies injected via constructors for testability and immutability
3. **Externalised Configuration**: Blocked countries/ISPs configurable without code changes
4. **H2 In-Memory Database**: Lightweight, zero-config, suitable for the test scenario
5. **Global Exception Handler**: Consistent error response format across all failure modes
6. **Factory Method on Entity**: `RequestLog.create()` encapsulates creation logic
