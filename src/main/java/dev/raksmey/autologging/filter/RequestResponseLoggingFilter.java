package dev.raksmey.autologging.filter;


import dev.raksmey.autologging.configuration.AutoLoggingProperties;
import dev.raksmey.autologging.support.MaskingUtils;
import dev.raksmey.autologging.support.PatternExclusionUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);
    private final AutoLoggingProperties properties;

    public RequestResponseLoggingFilter(AutoLoggingProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Skip logging if disabled
        if (!properties.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check if this path should be excluded
        String requestUri = request.getRequestURI();
        if (PatternExclusionUtils.isExcluded(requestUri, properties.getExcludePatterns())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Wrap requests and responses to enable multiple reads
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            // Log request
            if (shouldLog(properties.getLevel())) {
                logRequest(wrappedRequest);
            }

            // Process the request
            filterChain.doFilter(wrappedRequest, wrappedResponse);

            // Log response
            if (shouldLog(properties.getLevel())) {
                logResponse(wrappedRequest, wrappedResponse, startTime);
            }

        } finally {
            // Ensure response content is written to client
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void logRequest(ContentCachingRequestWrapper request) {
        try {
            Map<String, String> headers = properties.isLogHeaders() ? getHeaders(request) : Collections.emptyMap();
            String requestBody = getRequestBody(request);

            String message = String.format(
                    "HTTP Request => Method: %s, URI: %s, Headers: %s, Body: %s",
                    request.getMethod(),
                    request.getRequestURI(),
                    headers,
                    truncateIfNecessary(requestBody, properties.getMaxPayloadLength())
            );

            logMessage(properties.getLevel(), message);
        } catch (Exception e) {
            log.warn("Failed to log request: {}", e.getMessage());
        }
    }

    private void logResponse(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, long startTime) {
        try {
            long executionTime = System.currentTimeMillis() - startTime;
            Map<String, String> headers = properties.isLogHeaders() ? getHeaders(response) : Collections.emptyMap();
            String responseBody = getResponseBody(response);

            String message = String.format(
                    "HTTP Response => Method: %s, URI: %s, Status: %d, ExecutionTime: %dms, Headers: %s, Body: %s",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    executionTime,
                    headers,
                    truncateIfNecessary(responseBody, properties.getMaxPayloadLength())
            );

            logMessage(properties.getLevel(), message);
        } catch (Exception e) {
            log.warn("Failed to log response: {}", e.getMessage());
        }
    }

    private Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);

            // Mask sensitive headers
            if (properties.isMaskSensitiveData() && isSensitiveHeader(headerName)) {
                headerValue = "***MASKED***";
            }

            headers.put(headerName, headerValue);
        }
        return headers;
    }

    private Map<String, String> getHeaders(HttpServletResponse response) {
        Map<String, String> headers = new HashMap<>();
        for (String headerName : response.getHeaderNames()) {
            String headerValue = response.getHeader(headerName);

            // Mask sensitive headers
            if (properties.isMaskSensitiveData() && isSensitiveHeader(headerName)) {
                headerValue = "***MASKED***";
            }

            headers.put(headerName, headerValue);
        }
        return headers;
    }

    private boolean isSensitiveHeader(String headerName) {
        String lowerHeader = headerName.toLowerCase();
        for (String sensitiveField : properties.getSensitiveFields()) {
            if (lowerHeader.contains(sensitiveField.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        try {
            byte[] content = request.getContentAsByteArray();
            if (content.length > 0) {
                String body = new String(content, request.getCharacterEncoding());
                return MaskingUtils.maskSensitiveData(body, properties).toString();
            }
        } catch (Exception e) {
            log.warn("Failed to read request body: {}", e.getMessage());
        }
        return "";
    }

    private String getResponseBody(ContentCachingResponseWrapper response) {
        try {
            byte[] content = response.getContentAsByteArray();
            if (content.length > 0) {
                String body = new String(content, response.getCharacterEncoding());
                return MaskingUtils.maskSensitiveData(body, properties).toString();
            }
        } catch (Exception e) {
            log.warn("Failed to read response body: {}", e.getMessage());
        }
        return "";
    }

    private String truncateIfNecessary(String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            return value.substring(0, maxLength) + "... [truncated]";
        }
        return value;
    }

    private boolean shouldLog(AutoLoggingProperties.Level level) {
        switch (level) {
            case TRACE: return log.isTraceEnabled();
            case DEBUG: return log.isDebugEnabled();
            case WARN: return log.isWarnEnabled();
            case ERROR: return log.isErrorEnabled();
            default: return log.isInfoEnabled();
        }
    }

    private void logMessage(AutoLoggingProperties.Level level, String message) {
        switch (level) {
            case TRACE -> log.trace(message);
            case DEBUG -> log.debug(message);
            case WARN -> log.warn(message);
            case ERROR -> log.error(message);
            default -> log.info(message);
        }
    }
}