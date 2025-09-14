package dev.raksmey.autologging.support;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.raksmey.autologging.configuration.AutoLoggingProperties;

import java.util.Arrays;

public class MaskingUtils {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String MASKED_VALUE = "***MASKED***";

    public static Object maskSensitiveData(Object data, AutoLoggingProperties properties) {
        if (!properties.isMaskSensitiveData() || data == null) {
            return data;
        }

        try {
            JsonNode node = objectMapper.valueToTree(data);
            maskSensitiveFields(node, properties.getSensitiveFields());
            return objectMapper.treeToValue(node, Object.class);
        } catch (Exception e) {
            // If masking fails, return the original data
            return data;
        }
    }

    private static void maskSensitiveFields(JsonNode node, String[] sensitiveFields) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            objectNode.fields().forEachRemaining(entry -> {
                String fieldName = entry.getKey().toLowerCase();
                JsonNode value = entry.getValue();

                if (Arrays.stream(sensitiveFields)
                        .anyMatch(sensitive -> fieldName.contains(sensitive.toLowerCase()))) {
                    objectNode.put(entry.getKey(), MASKED_VALUE);
                } else if (value.isObject() || value.isArray()) {
                    maskSensitiveFields(value, sensitiveFields);
                }
            });
        } else if (node.isArray()) {
            ArrayNode arrayNode = (ArrayNode) node;
            for (int i = 0; i < arrayNode.size(); i++) {
                JsonNode element = arrayNode.get(i);
                if (element.isObject() || element.isArray()) {
                    maskSensitiveFields(element, sensitiveFields);
                }
            }
        }
    }
}
