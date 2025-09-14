# Spring AOP Request Logger Starter

## Features

- Auto-logs requests/responses, headers, body (with sensitive data masking)
- Performance monitoring (execution time)
- Exception logging
- Audit logging (user actions)
- Trace/correlation ID propagation
- Metrics collection
- Structured log format option
- Fully configurable via properties

## Usage

Just add the dependency:

```xml
<dependency>
  <groupId>com.example</groupId>
  <artifactId>spring-aop-request-logger</artifactId>
  <version>1.0.0</version>
</dependency>
```
or Gradle:
```groovy
implementation 'com.example:spring-aop-request-logger:1.0.0'
```

## Configuration

```yaml
requestlogger:
  enabled: true
  exclude-paths: ["/health", "/metrics"]
  log-headers: true
  log-body: true
  mask-sensitive: true
  log-format: json
  trace-id: true
  audit: true
  metrics: true
  execution-time: true
  exceptions: true
```

## Extensibility

- Toggle features on/off with properties
- Extend aspect classes for custom behaviors

## License

MIT