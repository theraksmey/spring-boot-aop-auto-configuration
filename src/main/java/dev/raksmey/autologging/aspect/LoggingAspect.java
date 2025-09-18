package dev.raksmey.autologging.aspect;

import dev.raksmey.autologging.annotation.NoLogging;
import dev.raksmey.autologging.configuration.AutoLoggingProperties;
import dev.raksmey.autologging.support.LoggingMessageBuilder;
import dev.raksmey.autologging.support.PatternExclusionUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.Arrays;

@Aspect
public class LoggingAspect {

    private final AutoLoggingProperties properties;
    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    public LoggingAspect(AutoLoggingProperties properties) {
        this.properties = properties;
    }

    @Around("@within(org.springframework.web.bind.annotation.RestController) || " +
            "@within(org.springframework.stereotype.Controller) || " +
            "(@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PatchMapping))")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // Check if logging is disabled for this method or class
        if (method.isAnnotationPresent(NoLogging.class) ||
                method.getDeclaringClass().isAnnotationPresent(NoLogging.class)) {
            return joinPoint.proceed();
        }

        String endpoint = getEndpoint(method);

        // NEW: Check if template expression exclusion is enabled and endpoint contains templates
        if (properties.isExcludeTemplateExpressions() && containsTemplateExpression(endpoint)) {
            return joinPoint.proceed();
        }

        String fullPath = buildFullPath(method.getDeclaringClass(), endpoint);

        // Check if this endpoint should be excluded
        if (PatternExclusionUtils.isExcluded(fullPath, properties.getExcludePatterns())) {
            return joinPoint.proceed();
        }

        String controllerName = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        Object[] args = joinPoint.getArgs();

        // Log request
        if (shouldLog(properties.getLevel())) {
            String requestMessage = LoggingMessageBuilder.buildRequestMessage(
                    controllerName, methodName, endpoint, args, properties
            );
            loggerMessage(properties.getLevel(), requestMessage);
        }

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            // Log response
            if (shouldLog(properties.getLevel())) {
                String responseMessage = LoggingMessageBuilder.buildResponseMessage(
                        controllerName, methodName, endpoint, result, executionTime, properties
                );
                loggerMessage(properties.getLevel(), responseMessage);
            }

            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;

            // Log error
            if (shouldLog(properties.getLevel())) {
                String errorMessage = LoggingMessageBuilder.buildErrorMessage(
                        controllerName, methodName, endpoint, e, executionTime, properties
                );
                loggerMessage(properties.getLevel(), errorMessage);
            }

            throw e;
        }
    }

    private boolean containsTemplateExpression(String endpoint) {
        return endpoint != null && endpoint.contains("${");
    }

    private String buildFullPath(Class<?> clazz, String methodPath) {
        String classPath = "";

        if (clazz.isAnnotationPresent(RequestMapping.class)) {
            RequestMapping classMapping = clazz.getAnnotation(RequestMapping.class);
            if (classMapping.value().length > 0) {
                classPath = classMapping.value()[0];
            }
        }

        // Clean up method path (remove array brackets if present)
        String cleanMethodPath = methodPath.replaceAll("[\\[\\]]", "");
        if (cleanMethodPath.equals("Unknown endpoint") || cleanMethodPath.isEmpty()) {
            return classPath;
        }

        return classPath + cleanMethodPath;
    }

    private String getEndpoint(Method method) {
        // Extract endpoint from mapping annotations
        if (method.isAnnotationPresent(RequestMapping.class)) {
            return Arrays.toString(method.getAnnotation(RequestMapping.class).value());
        } else if (method.isAnnotationPresent(GetMapping.class)) {
            return Arrays.toString(method.getAnnotation(GetMapping.class).value());
        } else if (method.isAnnotationPresent(PostMapping.class)) {
            return Arrays.toString(method.getAnnotation(PostMapping.class).value());
        } else if (method.isAnnotationPresent(PutMapping.class)) {
            return Arrays.toString(method.getAnnotation(PutMapping.class).value());
        } else if (method.isAnnotationPresent(DeleteMapping.class)) {
            return Arrays.toString(method.getAnnotation(DeleteMapping.class).value());
        } else if (method.isAnnotationPresent(PatchMapping.class)) {
            return Arrays.toString(method.getAnnotation(PatchMapping.class).value());
        }

        // Check class level mappings
        Class<?> clazz = method.getDeclaringClass();
        if (clazz.isAnnotationPresent(RequestMapping.class)) {
            String classPath = Arrays.toString(clazz.getAnnotation(RequestMapping.class).value());
            return classPath + "/[method-path]";
        }

        return "Unknown endpoint";
    }

    private boolean shouldLog(AutoLoggingProperties.Level level) {
        return logger.isInfoEnabled() ||
                (level == AutoLoggingProperties.Level.DEBUG && logger.isDebugEnabled()) ||
                (level == AutoLoggingProperties.Level.TRACE && logger.isTraceEnabled());
    }

    private void loggerMessage(AutoLoggingProperties.Level level, String message) {
        switch (level) {
            case TRACE -> logger.trace(message);
            case DEBUG -> logger.debug(message);
            case WARN -> logger.warn(message);
            case ERROR -> logger.error(message);
            default -> logger.info(message);
        }
    }
}