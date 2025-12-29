package com.example.userprofiling.profiling.interceptor;

import com.example.userprofiling.entity.Product;
import com.example.userprofiling.profiling.OperationLog;
import com.example.userprofiling.profiling.OperationType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// logs operations for profiling
@Component
public class OperationLoggingInterceptor {
    
    private static final Logger log = LoggerFactory.getLogger(OperationLoggingInterceptor.class);
    private static final String OPERATIONS_LOG_FILE = "logs/user-operations.json";
    private final ObjectMapper objectMapper;
    
    public OperationLoggingInterceptor() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }
    
    static {
        // Ensure logs directory exists
        try {
            Path logsDir = Paths.get("logs");
            if (!Files.exists(logsDir)) {
                Files.createDirectories(logsDir);
            }
        } catch (IOException e) {
            LoggerFactory.getLogger(OperationLoggingInterceptor.class)
                .error("Failed to create logs directory", e);
        }
    }
    
    public void logOperationStart(String methodName, String className, OperationType operationType, 
                                   Object[] args, Long userId, String userName) {
        try {
            MDC.put("userId", userId != null ? userId.toString() : "unknown");
            MDC.put("userName", userName != null ? userName : "unknown");
            MDC.put("operationType", operationType.name());
            MDC.put("methodName", methodName);
            MDC.put("className", className);
            
            Double productPrice = extractProductPrice(args, operationType);
            if (productPrice != null) {
                MDC.put("productPrice", productPrice.toString());
            }
            
            log.info("Operation started: {} in {}", methodName, className);
        } catch (Exception e) {
            log.error("Error logging operation start", e);
        }
    }
    
    public void logOperationEnd(String methodName, String className, OperationType operationType,
                               Object result, long executionTimeMs, Long userId, String userName,
                               Object[] args) {
        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setUserId(userId);
            operationLog.setUserName(userName);
            operationLog.setOperationType(operationType);
            operationLog.setMethodName(methodName);
            operationLog.setClassName(className);
            operationLog.setExecutionTimeMs(executionTimeMs);
            operationLog.setSuccess(true);
            
            // Extract parameters
            Map<String, Object> params = extractParameters(args, methodName);
            operationLog.setParameters(params);
            
            // Extract product price
            Double productPrice = extractProductPrice(args, operationType);
            if (productPrice == null && result instanceof Product) {
                productPrice = ((Product) result).getPrice();
            }
            operationLog.setProductPrice(productPrice);
            
            // Write to JSON log file
            writeOperationLog(operationLog);
            
            log.info("Operation completed: {} in {} - Execution time: {}ms", 
                    methodName, className, executionTimeMs);
            
            // Don't clear MDC - let it persist for scenario executor
            // MDC will be cleared when switching users or at end of scenario
        } catch (Exception e) {
            log.error("Error logging operation end", e);
            // Don't clear MDC on error either - preserve context
        }
    }
    
    public void logOperationError(String methodName, String className, OperationType operationType,
                                 Exception exception, long executionTimeMs, Long userId, String userName) {
        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setUserId(userId);
            operationLog.setUserName(userName);
            operationLog.setOperationType(operationType);
            operationLog.setMethodName(methodName);
            operationLog.setClassName(className);
            operationLog.setExecutionTimeMs(executionTimeMs);
            operationLog.setSuccess(false);
            operationLog.setErrorMessage(exception.getMessage());
            
            writeOperationLog(operationLog);
            
            log.error("Operation failed: {} in {} - Error: {}", 
                     methodName, className, exception.getMessage(), exception);
            
            // Don't clear MDC - preserve context for scenario executor
        } catch (Exception e) {
            log.error("Error logging operation error", e);
            // Don't clear MDC on error either
        }
    }
    
    private Double extractProductPrice(Object[] args, OperationType operationType) {
        if (args == null) return null;
        
        for (Object arg : args) {
            if (arg instanceof Product) {
                return ((Product) arg).getPrice();
            } else if (arg instanceof Long && operationType == OperationType.READ) {
                // For getProductById, we'll get price from result
                return null;
            }
        }
        return null;
    }
    
    private Map<String, Object> extractParameters(Object[] args, String methodName) {
        Map<String, Object> params = new HashMap<>();
        if (args == null) return params;
        
        for (int i = 0; i < args.length; i++) {
            if (args[i] != null) {
                String key = "param" + i;
                if (args[i] instanceof Long) {
                    params.put(key, args[i]);
                } else if (args[i] instanceof Product) {
                    Product p = (Product) args[i];
                    params.put("productId", p.getId());
                    params.put("productName", p.getName());
                    params.put("productPrice", p.getPrice());
                } else {
                    params.put(key, args[i].toString());
                }
            }
        }
        return params;
    }
    
    private void writeOperationLog(OperationLog operationLog) {
        try {
            Path logFile = Paths.get(OPERATIONS_LOG_FILE);
            if (!Files.exists(logFile)) {
                Files.createFile(logFile);
            }
            
            // Append JSON object (one per line for easy parsing)
            try (FileWriter writer = new FileWriter(OPERATIONS_LOG_FILE, true)) {
                String json = objectMapper.writeValueAsString(operationLog);
                writer.write(json + "\n");
                writer.flush();
            }
        } catch (IOException e) {
            log.error("Failed to write operation log", e);
        }
    }
}

