package com.example.userprofiling.profiling.annotation;

import com.example.userprofiling.profiling.OperationType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
    OperationType value() default OperationType.READ;
    String description() default "";
}

