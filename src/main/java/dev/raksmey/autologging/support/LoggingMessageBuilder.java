package dev.raksmey.autologging.support;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.raksmey.autologging.configuration.AutoLoggingProperties;
import org.springframework.http.ResponseEntity;

public class LoggingMessageBuilder {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String buildRequestMessage(String controller, String method,
                                             String endpoint, Object[] args,
                                             AutoLoggingProperties properties) {
        try {
            String arguments = objectMapper.writeValueAsString(
                    MaskingUtils.maskSensitiveData(args, properties)
            );

            return String.format("Request => Controller: %s, Method: %s, Endpoint: %s, Arguments: %s",
                    controller, method, endpoint,
                    truncateIfNecessary(arguments, properties.getMaxPayloadLength()));
        } catch (JsonProcessingException e) {
            return String.format("Request => Controller: %s, Method: %s, Endpoint: %s, Arguments: [Unable to serialize]",
                    controller, method, endpoint);
        }
    }

    public static String buildResponseMessage(String controller, String method,
                                              String endpoint, Object result,
                                              long executionTime, AutoLoggingProperties properties) {
        try {
            Object responseBody = result;
            if (result instanceof ResponseEntity) {
                responseBody = ((ResponseEntity<?>) result).getBody();
            }

            String response = objectMapper.writeValueAsString(
                    MaskingUtils.maskSensitiveData(responseBody, properties)
            );

            return String.format("Response => Controller: %s, Method: %s, Endpoint: %s, ExecutionTime: %dms, Response: %s",
                    controller, method, endpoint, executionTime,
                    truncateIfNecessary(response, properties.getMaxPayloadLength()));
        } catch (JsonProcessingException e) {
            return String.format("Response => Controller: %s, Method: %s, Endpoint: %s, ExecutionTime: %dms, Response: [Unable to serialize]",
                    controller, method, endpoint, executionTime);
        }
    }

    public static String buildErrorMessage(String controller, String method,
                                           String endpoint, Exception exception,
                                           long executionTime, AutoLoggingProperties properties) {
        return String.format("Error => Controller: %s, Method: %s, Endpoint: %s, ExecutionTime: %dms, Error: %s",
                controller, method, endpoint, executionTime, exception.getMessage());
    }

    private static String truncateIfNecessary(String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            return value.substring(0, maxLength) + "... [truncated]";
        }
        return value;
    }
}