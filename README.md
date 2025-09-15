# Auto-Logging Library

A powerful Spring Boot auto-logging library that automatically logs HTTP requests, responses, and controller method executions with configurable masking and exclusion patterns.

## Features

- ✅ **Automatic Request/Response Logging** - Logs all HTTP traffic automatically
- ✅ **Controller Method Logging** - Logs method execution with parameters and results
- ✅ **Sensitive Data Masking** - Automatically masks sensitive fields like passwords, tokens, etc.
- ✅ **Pattern-based Exclusion** - Exclude specific endpoints (Swagger, health checks, etc.)
- ✅ **Annotation-based Control** - Use `@NoLogging` to disable logging for specific methods/classes
- ✅ **Configurable Log Levels** - Support for TRACE, DEBUG, INFO, WARN, ERROR levels
- ✅ **Payload Truncation** - Prevent large payloads from clogging logs
- ✅ **Header Logging** - Optional header logging with sensitive header masking
- ✅ **Execution Time Tracking** - Measures and logs method execution time
- ✅ **Error Logging** - Comprehensive error logging with stack traces

## Installation

### Maven

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>dev.raksmey</groupId>
    <artifactId>auto-logging</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

Add the dependency to your `build.gradle`:

```groovy
implementation 'dev.raksmey:auto-logging:1.0.0'
```

## Quick Start

1. **Add the dependency** to your Spring Boot project
2. **Enable auto-logging** by adding `@EnableAutoLogging` to your main application class:

```java
@SpringBootApplication
@EnableAutoLogging
public class MyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyApplication.class, args);
    }
}
```

3. **Configure** logging settings in your `application.yml` or `application.properties`:

```yaml
raksmey:
  auto-logging:
    enabled: true
    level: INFO
    max-payload-length: 1000
    log-headers: true
    mask-sensitive-data: true
    sensitive-fields: 
      - password
      - token
      - secret
      - authorization
      - credit-card
    exclude-patterns:
      - /swagger-ui/**
      - /v3/api-docs/**
      - /webjars/**
      - /actuator/health
      - /actuator/info
```

## Configuration Options

| Property | Default | Description |
|----------|---------|-------------|
| `raksmey.auto-logging.enabled` | `true` | Enable/disable auto-logging |
| `raksmey.auto-logging.level` | `INFO` | Log level (TRACE, DEBUG, INFO, WARN, ERROR) |
| `raksmey.auto-logging.max-payload-length` | `1000` | Maximum payload length before truncation |
| `raksmey.auto-logging.log-headers` | `true` | Enable/disable header logging |
| `raksmey.auto-logging.mask-sensitive-data` | `true` | Enable/disable sensitive data masking |
| `raksmey.auto-logging.sensitive-fields` | `["password", "token", "secret", "authorization"]` | Fields to mask |
| `raksmey.auto-logging.exclude-patterns` | `["/swagger-ui/**", "/v3/api-docs/**", "/webjars/**"]` | URL patterns to exclude |

## Usage Examples

### Basic Controller

```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    @PostMapping
    public User createUser(@RequestBody User user) {
        // This will be automatically logged
        return userService.create(user);
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        // This will be automatically logged
        return userService.findById(id);
    }
}
```

### Disable Logging for Specific Methods

```java
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @NoLogging
    @GetMapping("/secrets")
    public SecretData getSecretData() {
        // This method won't be logged
        return secretService.getData();
    }
}
```

### Disable Logging for Entire Class

```java
@NoLogging
@RestController
@RequestMapping("/api/internal")
public class InternalController {
    // None of the methods in this class will be logged
    @GetMapping("/data")
    public InternalData getData() {
        return internalService.getData();
    }
}
```

## Sample Log Output

### HTTP Request Log
```
HTTP Request => Method: POST, URI: /api/users, Headers: {Content-Type=application/json, Authorization=***MASKED***}, Body: {"name":"John Doe","email":"john@example.com","password":"***MASKED***"}
```

### Controller Method Log
```
Request => Controller: UserController, Method: createUser, Endpoint: [/api/users], Arguments: [{"name":"John Doe","email":"john@example.com","password":"***MASKED***"}]
Response => Controller: UserController, Method: createUser, Endpoint: [/api/users], ExecutionTime: 45ms, Response: {"id":123,"name":"John Doe","email":"john@example.com"}
```

### Error Log
```
Error => Controller: UserController, Method: getUser, Endpoint: [/api/users/999], ExecutionTime: 12ms, Error: User not found with id: 999
```

## Advanced Configuration

### Custom Sensitive Fields

```yaml
raksmey:
  auto-logging:
    sensitive-fields:
      - password
      - token
      - secret
      - ssn
      - credit-card
      - cvv
      - pin
      - security-code
```

### Custom Exclusion Patterns

```yaml
raksmey:
  auto-logging:
    exclude-patterns:
      - /swagger-ui/**
      - /v3/api-docs/**
      - /webjars/**
      - /actuator/**
      - /health
      - /info
      - /metrics
      - /internal/**
      - /static/**
      - /public/**
```

### Different Log Levels for Different Environments

```yaml
# application-dev.yml
raksmey:
  auto-logging:
    level: DEBUG
    max-payload-length: 2000

# application-prod.yml
raksmey:
  auto-logging:
    level: INFO
    max-payload-length: 500
```

## Best Practices

1. **Use in Development**: Enable DEBUG level in development for detailed logs
2. **Use in Production**: Use INFO level in production and exclude health checks
3. **Mask Sensitive Data**: Always keep `mask-sensitive-data: true` in production
4. **Exclude Public Endpoints**: Exclude Swagger, Actuator, and static resources
5. **Limit Payload Size**: Set appropriate `max-payload-length` to avoid large logs

## Troubleshooting

### Logging Not Working
1. Check if `@EnableAutoLogging` is present on your main class
2. Verify `raksmey.auto-logging.enabled` is `true`
3. Check your log level configuration

### Sensitive Data Not Masked
1. Ensure `mask-sensitive-data` is `true`
2. Check if the field name is in `sensitive-fields` list
3. Verify the field name matching is case-insensitive

### Performance Issues
1. Reduce `max-payload-length` for large payloads
2. Disable header logging if not needed: `log-headers: false`
3. Exclude unnecessary endpoints using `exclude-patterns`

## Contributing

We welcome contributions! Please feel free to submit issues and pull requests.

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/new-feature`
3. Commit your changes: `git commit -am 'Add new feature'`
4. Push to the branch: `git push origin feature/new-feature`
5. Submit a pull request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Support

If you have any questions or need help, please:
1. Check the [documentation](#)
2. Search existing [issues](#)
3. Create a new [issue](#)

## Version History

- **1.0.0** (Current)
    - Initial release
    - Automatic HTTP request/response logging
    - Controller method execution logging
    - Sensitive data masking
    - Pattern-based exclusion
    - Annotation-based control

---

**Note**: This library is designed for Spring Boot applications and requires Spring Web MVC to function properly.