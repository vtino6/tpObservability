package com.example.userprofiling.profiling.lps;

import com.example.userprofiling.profiling.lps.components.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

// structured log entry with components
public class LogEntry {
    
    @JsonProperty("timestamp")
    private TimestampInfo timestamp;
    
    @JsonProperty("event")
    private EventInfo event;
    
    @JsonProperty("user")
    private UserInfo user;
    
    @JsonProperty("action")
    private ActionInfo action;
    
    @JsonProperty("context")
    private ContextInfo context;
    
    @JsonProperty("result")
    private ResultInfo result;
    
    public LogEntry() {
    }
    
    private LogEntry(LogEntryBuilder builder) {
        this.timestamp = builder.timestamp;
        this.event = builder.event;
        this.user = builder.user;
        this.action = builder.action;
        this.context = builder.context;
        this.result = builder.result;
    }
    
    // Getters
    public TimestampInfo getTimestamp() {
        return timestamp;
    }
    
    public EventInfo getEvent() {
        return event;
    }
    
    public UserInfo getUser() {
        return user;
    }
    
    public ActionInfo getAction() {
        return action;
    }
    
    public ContextInfo getContext() {
        return context;
    }
    
    public ResultInfo getResult() {
        return result;
    }
    
    // Setters (for Jackson deserialization)
    public void setTimestamp(TimestampInfo timestamp) {
        this.timestamp = timestamp;
    }
    
    public void setEvent(EventInfo event) {
        this.event = event;
    }
    
    public void setUser(UserInfo user) {
        this.user = user;
    }
    
    public void setAction(ActionInfo action) {
        this.action = action;
    }
    
    public void setContext(ContextInfo context) {
        this.context = context;
    }
    
    public void setResult(ResultInfo result) {
        this.result = result;
    }
    
    /**
     * Convert to JSON string
     */
    public String toJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize LogEntry to JSON", e);
        }
    }
    
    /**
     * Create LogEntry from JSON string
     */
    public static LogEntry fromJson(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.findAndRegisterModules(); // For LocalDateTime support
            return mapper.readValue(json, LogEntry.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize LogEntry from JSON", e);
        }
    }
    
    /**
     * Builder for LogEntry
     */
    public static LogEntryBuilder builder() {
        return new LogEntryBuilder();
    }
    
    /**
     * Builder class
     */
    public static class LogEntryBuilder {
        private TimestampInfo timestamp;
        private EventInfo event;
        private UserInfo user;
        private ActionInfo action;
        private ContextInfo context;
        private ResultInfo result;
        
        public LogEntryBuilder withTimestamp(TimestampInfo timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public LogEntryBuilder withEvent(EventInfo event) {
            this.event = event;
            return this;
        }
        
        public LogEntryBuilder withUser(UserInfo user) {
            this.user = user;
            return this;
        }
        
        public LogEntryBuilder withAction(ActionInfo action) {
            this.action = action;
            return this;
        }
        
        public LogEntryBuilder withContext(ContextInfo context) {
            this.context = context;
            return this;
        }
        
        public LogEntryBuilder withResult(ResultInfo result) {
            this.result = result;
            return this;
        }
        
        public LogEntry build() {
            return new LogEntry(this);
        }
    }
}

