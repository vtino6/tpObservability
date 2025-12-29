package com.example.userprofiling.profiling.aspect;

import com.example.userprofiling.profiling.OperationType;
import com.example.userprofiling.profiling.annotation.LogOperation;
import com.example.userprofiling.profiling.interceptor.OperationLoggingInterceptor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

// intercepts service methods and logs operations
@Aspect
@Component
public class OperationLoggingAspect {
    
    @Autowired
    private OperationLoggingInterceptor loggingInterceptor;
    
    @Around("execution(* com.example.userprofiling.service.*.*(..))")
    public Object logOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();
        
        OperationType operationType = determineOperationType(methodName, method);
        
        Long userId = getUserIdFromMDC();
        String userName = MDC.get("userName");
        
        long startTime = System.currentTimeMillis();
        Object result = null;
        
        try {
            // Log operation start
            loggingInterceptor.logOperationStart(methodName, className, operationType, 
                                                 args, userId, userName);
            
            // Execute the method
            result = joinPoint.proceed();
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Log operation end
            loggingInterceptor.logOperationEnd(methodName, className, operationType, 
                                              result, executionTime, userId, userName, args);
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Log operation error
            loggingInterceptor.logOperationError(methodName, className, operationType, 
                                                e, executionTime, userId, userName);
            throw e;
        }
    }
    
    private OperationType determineOperationType(String methodName, Method method) {
        LogOperation annotation = method.getAnnotation(LogOperation.class);
        if (annotation != null) {
            return annotation.value();
        }
        
        String lowerName = methodName.toLowerCase();
        if (lowerName.startsWith("get") || lowerName.startsWith("find") || 
            lowerName.startsWith("read") || lowerName.contains("all")) {
            return OperationType.READ;
        } else if (lowerName.startsWith("create") || lowerName.startsWith("add") || 
                   lowerName.startsWith("update") || lowerName.startsWith("delete") || 
                   lowerName.startsWith("save") || lowerName.startsWith("remove")) {
            return OperationType.WRITE;
        } else if (lowerName.contains("search") || lowerName.contains("filter") || 
                   lowerName.contains("price") || lowerName.contains("expensive")) {
            return OperationType.SEARCH;
        }
        return OperationType.READ; // Default
    }
    
    private Long getUserIdFromMDC() {
        String userIdStr = MDC.get("userId");
        if (userIdStr != null && !userIdStr.equals("unknown")) {
            try {
                return Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}

