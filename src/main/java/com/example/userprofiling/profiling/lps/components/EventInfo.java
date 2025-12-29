package com.example.userprofiling.profiling.lps.components;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;

public class EventInfo {
    
    @JsonProperty("eventType")
    private String eventType;        // READ, WRITE, SEARCH
    
    @JsonProperty("eventStatus")
    private String eventStatus;       // SUCCESS, FAILURE, PENDING
    
    @JsonProperty("eventId")
    private String eventId;           // Unique event identifier
    
    @JsonProperty("metadata")
    private Map<String, Object> metadata;
    
    // Default constructor
    public EventInfo() {
        this.metadata = new HashMap<>();
    }
    
    // Constructor with builder
    private EventInfo(EventInfoBuilder builder) {
        this.eventType = builder.eventType;
        this.eventStatus = builder.eventStatus != null ? builder.eventStatus : "SUCCESS";
        this.eventId = builder.eventId;
        this.metadata = builder.metadata != null ? builder.metadata : new HashMap<>();
    }
    
    // Getters
    public String getEventType() {
        return eventType;
    }
    
    public String getEventStatus() {
        return eventStatus;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    // Setters
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    public static EventInfoBuilder builder() {
        return new EventInfoBuilder();
    }
    
    public static class EventInfoBuilder {
        private String eventType;
        private String eventStatus;
        private String eventId;
        private Map<String, Object> metadata;
        
        public EventInfoBuilder eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }
        
        public EventInfoBuilder eventStatus(String eventStatus) {
            this.eventStatus = eventStatus;
            return this;
        }
        
        public EventInfoBuilder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }
        
        public EventInfoBuilder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }
        
        public EventInfoBuilder addMetadata(String key, Object value) {
            if (this.metadata == null) {
                this.metadata = new HashMap<>();
            }
            this.metadata.put(key, value);
            return this;
        }
        
        public EventInfo build() {
            return new EventInfo(this);
        }
    }
}

