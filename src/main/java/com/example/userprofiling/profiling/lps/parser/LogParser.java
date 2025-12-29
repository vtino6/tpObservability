package com.example.userprofiling.profiling.lps.parser;

import com.example.userprofiling.profiling.OperationType;
import com.example.userprofiling.profiling.lps.LogEntry;
import com.example.userprofiling.profiling.lps.components.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// parses json logs into logentry objects
@Component
public class LogParser {
    
    private static final Logger log = LoggerFactory.getLogger(LogParser.class);
    private final ObjectMapper objectMapper;
    
    public LogParser() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }
    
    public List<LogEntry> parseLogFile(String filePath) {
        List<LogEntry> entries = new ArrayList<>();
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                LogEntry entry = parseLogEntry(line);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        } catch (IOException e) {
            log.error("Error reading log file: {}", filePath, e);
        }
        
        return entries;
    }
    
    /**
     * Parse a single log entry from JSON string
     */
    public LogEntry parseLogEntry(String jsonLine) {
        try {
            JsonNode root = objectMapper.readTree(jsonLine);
            
            return LogEntry.builder()
                .withTimestamp(parseTimestamp(root))
                .withEvent(parseEvent(root))
                .withUser(parseUser(root))
                .withAction(parseAction(root))
                .withContext(parseContext(root))
                .withResult(parseResult(root))
                .build();
        } catch (Exception e) {
            log.warn("Failed to parse log entry: {}", jsonLine, e);
            return null;
        }
    }
    
    /**
     * Parse Timestamp component
     */
    private TimestampInfo parseTimestamp(JsonNode root) {
        JsonNode timestampNode = root.path("timestamp");
        
        if (timestampNode.isMissingNode()) {
            // Try to parse from root level
            String timestampStr = extractString(root, "timestamp", null);
            LocalDateTime timestamp = timestampStr != null ? 
                LocalDateTime.parse(timestampStr.replace(" ", "T")) : LocalDateTime.now();
            
            return TimestampInfo.builder()
                .timestamp(timestamp)
                .timezone("UTC")
                .build();
        }
        
        LocalDateTime timestamp = null;
        if (timestampNode.isTextual()) {
            timestamp = LocalDateTime.parse(timestampNode.asText().replace(" ", "T"));
        } else if (timestampNode.isObject()) {
            String timestampStr = extractString(timestampNode, "timestamp", null);
            if (timestampStr != null) {
                timestamp = LocalDateTime.parse(timestampStr.replace(" ", "T"));
            }
        }
        
        return TimestampInfo.builder()
            .timestamp(timestamp != null ? timestamp : LocalDateTime.now())
            .timezone(extractString(timestampNode, "timezone", "UTC"))
            .epochMillis(extractLong(timestampNode, "epochMillis"))
            .build();
    }
    
    /**
     * Parse Event component
     */
    private EventInfo parseEvent(JsonNode root) {
        JsonNode eventNode = root.path("event");
        JsonNode operationTypeNode = root.path("operationType");
        
        String eventType = extractString(eventNode, "eventType", null);
        if (eventType == null && !operationTypeNode.isMissingNode()) {
            eventType = operationTypeNode.asText();
        }
        
        return EventInfo.builder()
            .eventType(eventType)
            .eventStatus(extractString(eventNode, "eventStatus", "SUCCESS"))
            .eventId(extractString(eventNode, "eventId", null))
            .metadata(extractMap(eventNode, "metadata"))
            .build();
    }
    
    /**
     * Parse User component
     */
    private UserInfo parseUser(JsonNode root) {
        JsonNode userNode = root.path("user");
        
        if (userNode.isMissingNode()) {
            // Try to extract from root level (for backward compatibility)
            return UserInfo.builder()
                .userId(extractLong(root, "userId"))
                .userName(extractString(root, "userName", null))
                .userEmail(extractString(root, "userEmail", null))
                .build();
        }
        
        return UserInfo.builder()
            .userId(extractLong(userNode, "userId"))
            .userName(extractString(userNode, "userName", null))
            .userEmail(extractString(userNode, "userEmail", null))
            .sessionId(extractString(userNode, "sessionId", null))
            .userAttributes(extractStringMap(userNode, "userAttributes"))
            .build();
    }
    
    /**
     * Parse Action component
     */
    private ActionInfo parseAction(JsonNode root) {
        JsonNode actionNode = root.path("action");
        
        if (actionNode.isMissingNode()) {
            // Try to extract from root level
            String className = extractString(root, "className", null);
            String methodName = extractString(root, "methodName", null);
            String operationTypeStr = extractString(root, "operationType", null);
            OperationType operationType = operationTypeStr != null ? 
                OperationType.valueOf(operationTypeStr) : null;
            
            return ActionInfo.builder()
                .methodName(methodName)
                .className(className)
                .operationType(operationType)
                .build();
        }
        
        String operationTypeStr = extractString(actionNode, "operationType", null);
        OperationType operationType = null;
        if (operationTypeStr != null) {
            try {
                operationType = OperationType.valueOf(operationTypeStr);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid operation type: {}", operationTypeStr);
            }
        }
        
        return ActionInfo.builder()
            .methodName(extractString(actionNode, "methodName", null))
            .className(extractString(actionNode, "className", null))
            .packageName(extractString(actionNode, "packageName", null))
            .operationType(operationType)
            .actionDescription(extractString(actionNode, "actionDescription", null))
            .build();
    }
    
    /**
     * Parse Context component
     */
    private ContextInfo parseContext(JsonNode root) {
        JsonNode contextNode = root.path("context");
        
        if (contextNode.isMissingNode()) {
            // Try to extract from root level
            return ContextInfo.builder()
                .parameters(extractMap(root, "parameters"))
                .executionTimeMs(extractLong(root, "executionTimeMs"))
                .threadName(extractString(root, "threadName", null))
                .build();
        }
        
        return ContextInfo.builder()
            .parameters(extractMap(contextNode, "parameters"))
            .executionTimeMs(extractLong(contextNode, "executionTimeMs"))
            .threadName(extractString(contextNode, "threadName", null))
            .requestId(extractString(contextNode, "requestId", null))
            .additionalContext(extractMap(contextNode, "additionalContext"))
            .build();
    }
    
    /**
     * Parse Result component
     */
    private ResultInfo parseResult(JsonNode root) {
        JsonNode resultNode = root.path("result");
        
        boolean success = extractBoolean(root, "success", true);
        if (!resultNode.isMissingNode()) {
            success = extractBoolean(resultNode, "success", success);
        }
        
        return ResultInfo.builder()
            .success(success)
            .result(extractObject(resultNode.isMissingNode() ? root : resultNode, "result"))
            .errorMessage(extractString(resultNode.isMissingNode() ? root : resultNode, "errorMessage", null))
            .errorType(extractString(resultNode.isMissingNode() ? root : resultNode, "errorType", null))
            .productPrice(extractDouble(resultNode.isMissingNode() ? root : resultNode, "productPrice"))
            .productId(extractLong(resultNode.isMissingNode() ? root : resultNode, "productId"))
            .resultMetadata(extractMap(resultNode.isMissingNode() ? root : resultNode, "resultMetadata"))
            .build();
    }
    
    // Helper methods for extracting values from JsonNode
    
    private String extractString(JsonNode node, String field, String defaultValue) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || fieldNode.isNull()) {
            return defaultValue;
        }
        return fieldNode.asText();
    }
    
    private Long extractLong(JsonNode node, String field) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || fieldNode.isNull()) {
            return null;
        }
        return fieldNode.asLong();
    }
    
    private Double extractDouble(JsonNode node, String field) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || fieldNode.isNull()) {
            return null;
        }
        return fieldNode.asDouble();
    }
    
    private boolean extractBoolean(JsonNode node, String field, boolean defaultValue) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || fieldNode.isNull()) {
            return defaultValue;
        }
        return fieldNode.asBoolean();
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> extractMap(JsonNode node, String field) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || !fieldNode.isObject()) {
            return new HashMap<>();
        }
        return objectMapper.convertValue(fieldNode, Map.class);
    }
    
    private Map<String, String> extractStringMap(JsonNode node, String field) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || !fieldNode.isObject()) {
            return new HashMap<>();
        }
        Map<String, String> result = new HashMap<>();
        fieldNode.fields().forEachRemaining(entry -> {
            result.put(entry.getKey(), entry.getValue().asText());
        });
        return result;
    }
    
    private Object extractObject(JsonNode node, String field) {
        JsonNode fieldNode = node.path(field);
        if (fieldNode.isMissingNode() || fieldNode.isNull()) {
            return null;
        }
        return objectMapper.convertValue(fieldNode, Object.class);
    }
}

