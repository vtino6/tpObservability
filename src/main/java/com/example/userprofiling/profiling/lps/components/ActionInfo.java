package com.example.userprofiling.profiling.lps.components;

import com.example.userprofiling.profiling.OperationType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class ActionInfo {
    
    @JsonProperty("methodName")
    private String methodName;
    
    @JsonProperty("className")
    private String className;
    
    @JsonProperty("packageName")
    private String packageName;
    
    @JsonProperty("operationType")
    private OperationType operationType;
    
    @JsonProperty("actionDescription")
    private String actionDescription;
    
    @JsonProperty("parameterTypes")
    private List<String> parameterTypes;
    
    // Default constructor
    public ActionInfo() {
        this.parameterTypes = new ArrayList<>();
    }
    
    // Constructor with builder
    private ActionInfo(ActionInfoBuilder builder) {
        this.methodName = builder.methodName;
        this.className = builder.className;
        this.packageName = builder.packageName;
        this.operationType = builder.operationType;
        this.actionDescription = builder.actionDescription;
        this.parameterTypes = builder.parameterTypes != null ? builder.parameterTypes : new ArrayList<>();
    }
    
    // Getters
    public String getMethodName() {
        return methodName;
    }
    
    public String getClassName() {
        return className;
    }
    
    public String getPackageName() {
        return packageName;
    }
    
    public OperationType getOperationType() {
        return operationType;
    }
    
    public String getActionDescription() {
        return actionDescription;
    }
    
    public List<String> getParameterTypes() {
        return parameterTypes;
    }
    
    // Setters
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }
    
    public void setClassName(String className) {
        this.className = className;
    }
    
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    
    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }
    
    public void setActionDescription(String actionDescription) {
        this.actionDescription = actionDescription;
    }
    
    public void setParameterTypes(List<String> parameterTypes) {
        this.parameterTypes = parameterTypes;
    }
    
    public static ActionInfoBuilder builder() {
        return new ActionInfoBuilder();
    }
    
    public static class ActionInfoBuilder {
        private String methodName;
        private String className;
        private String packageName;
        private OperationType operationType;
        private String actionDescription;
        private List<String> parameterTypes;
        
        public ActionInfoBuilder methodName(String methodName) {
            this.methodName = methodName;
            return this;
        }
        
        public ActionInfoBuilder className(String className) {
            this.className = className;
            return this;
        }
        
        public ActionInfoBuilder packageName(String packageName) {
            this.packageName = packageName;
            return this;
        }
        
        public ActionInfoBuilder operationType(OperationType operationType) {
            this.operationType = operationType;
            return this;
        }
        
        public ActionInfoBuilder actionDescription(String actionDescription) {
            this.actionDescription = actionDescription;
            return this;
        }
        
        public ActionInfoBuilder parameterTypes(List<String> parameterTypes) {
            this.parameterTypes = parameterTypes;
            return this;
        }
        
        public ActionInfoBuilder addParameterType(String type) {
            if (this.parameterTypes == null) {
                this.parameterTypes = new ArrayList<>();
            }
            this.parameterTypes.add(type);
            return this;
        }
        
        public ActionInfo build() {
            return new ActionInfo(this);
        }
    }
}

