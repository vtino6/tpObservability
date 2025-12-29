package com.example.userprofiling.profiling.lps.components;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;

public class ContextInfo {
    
    @JsonProperty("parameters")
    private Map<String, Object> parameters;
    
    @JsonProperty("executionTimeMs")
    private Long executionTimeMs;
    
    @JsonProperty("threadName")
    private String threadName;
    
    @JsonProperty("requestId")
    private String requestId;
    
    @JsonProperty("additionalContext")
    private Map<String, Object> additionalContext;
    
    // Default constructor
    public ContextInfo() {
        this.parameters = new HashMap<>();
        this.additionalContext = new HashMap<>();
    }
    
    // Constructor with builder
    private ContextInfo(ContextInfoBuilder builder) {
        this.parameters = builder.parameters != null ? builder.parameters : new HashMap<>();
        this.executionTimeMs = builder.executionTimeMs;
        this.threadName = builder.threadName;
        this.requestId = builder.requestId;
        this.additionalContext = builder.additionalContext != null ? builder.additionalContext : new HashMap<>();
    }
    
    // Getters
    public Map<String, Object> getParameters() {
        return parameters;
    }
    
    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public String getThreadName() {
        return threadName;
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public Map<String, Object> getAdditionalContext() {
        return additionalContext;
    }
    
    // Setters
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
    
    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    public void setThreadName(String threadName) {
        this.threadName = threadName;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public void setAdditionalContext(Map<String, Object> additionalContext) {
        this.additionalContext = additionalContext;
    }
    
    public static ContextInfoBuilder builder() {
        return new ContextInfoBuilder();
    }
    
    public static class ContextInfoBuilder {
        private Map<String, Object> parameters;
        private Long executionTimeMs;
        private String threadName;
        private String requestId;
        private Map<String, Object> additionalContext;
        
        public ContextInfoBuilder parameters(Map<String, Object> parameters) {
            this.parameters = parameters;
            return this;
        }
        
        public ContextInfoBuilder parameter(String key, Object value) {
            if (this.parameters == null) {
                this.parameters = new HashMap<>();
            }
            this.parameters.put(key, value);
            return this;
        }
        
        public ContextInfoBuilder executionTimeMs(Long executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
            return this;
        }
        
        public ContextInfoBuilder threadName(String threadName) {
            this.threadName = threadName;
            return this;
        }
        
        public ContextInfoBuilder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }
        
        public ContextInfoBuilder additionalContext(Map<String, Object> additionalContext) {
            this.additionalContext = additionalContext;
            return this;
        }
        
        public ContextInfoBuilder addContext(String key, Object value) {
            if (this.additionalContext == null) {
                this.additionalContext = new HashMap<>();
            }
            this.additionalContext.put(key, value);
            return this;
        }
        
        public ContextInfo build() {
            return new ContextInfo(this);
        }
    }
}

