package com.example.userprofiling.profiling.spoon;

import spoon.processing.AbstractProcessor;
import spoon.reflect.code.CtBlock;
import spoon.reflect.code.CtStatement;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.declaration.ModifierKind;
import spoon.reflect.factory.Factory;

import java.util.List;

// spoon processor - not used, kept aop instead
public class LoggingProcessor extends AbstractProcessor<CtMethod<?>> {

    @Override
    public void process(CtMethod<?> method) {
        // Only process methods in service classes
        CtClass<?> parentClass = method.getParent(CtClass.class);
        if (parentClass == null || !parentClass.getSimpleName().endsWith("Service")) {
            return;
        }

        // Skip private methods
        if (method.hasModifier(ModifierKind.PRIVATE)) {
            return;
        }
        
        // Skip constructors (check if method name matches class name)
        if (method.getSimpleName().equals(parentClass.getSimpleName())) {
            return;
        }

        // Get the method body
        CtBlock<?> body = method.getBody();
        if (body == null) {
            return;
        }

        Factory factory = method.getFactory();
        List<CtStatement> statements = body.getStatements();

        // Determine operation type based on method name
        String methodName = method.getSimpleName();
        String operationType = determineOperationType(methodName);

        // Create logging statement at method entry
        String logEntry = String.format(
            "org.slf4j.MDC.put(\"operationType\", \"%s\"); " +
            "org.slf4j.MDC.put(\"methodName\", \"%s\"); " +
            "org.slf4j.MDC.put(\"className\", \"%s\"); " +
            "org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(%s.class); " +
            "long startTime = System.currentTimeMillis(); " +
            "log.info(\"Operation started: {} in {}\", \"%s\", \"%s\");",
            operationType,
            methodName,
            parentClass.getSimpleName(),
            parentClass.getSimpleName(),
            methodName,
            parentClass.getSimpleName()
        );

        // Create logging statement at method exit (before return)
        String logExit = String.format(
            "long executionTime = System.currentTimeMillis() - startTime; " +
            "log.info(\"Operation completed: {} in {} - Execution time: {}ms\", \"%s\", \"%s\", executionTime); " +
            "org.slf4j.MDC.remove(\"operationType\"); " +
            "org.slf4j.MDC.remove(\"methodName\"); " +
            "org.slf4j.MDC.remove(\"className\");"
        );

    }

    private String determineOperationType(String methodName) {
        String lowerName = methodName.toLowerCase();
        if (lowerName.startsWith("get") || lowerName.startsWith("find") || lowerName.startsWith("read")) {
            return "READ";
        } else if (lowerName.startsWith("create") || lowerName.startsWith("add") || 
                   lowerName.startsWith("update") || lowerName.startsWith("delete") || 
                   lowerName.startsWith("save") || lowerName.startsWith("remove")) {
            return "WRITE";
        } else if (lowerName.contains("search") || lowerName.contains("filter") || lowerName.contains("price")) {
            return "SEARCH";
        }
        return "UNKNOWN";
    }
}

