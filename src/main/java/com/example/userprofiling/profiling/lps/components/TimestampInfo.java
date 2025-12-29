package com.example.userprofiling.profiling.lps.components;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class TimestampInfo {
    
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("timezone")
    private String timezone;
    
    @JsonProperty("epochMillis")
    private Long epochMillis;
    
    // Default constructor
    public TimestampInfo() {
    }
    
    // Constructor with builder
    private TimestampInfo(TimestampInfoBuilder builder) {
        this.timestamp = builder.timestamp;
        this.timezone = builder.timezone != null ? builder.timezone : "UTC";
        this.epochMillis = builder.epochMillis;
        
        // Calculate epochMillis if not provided
        if (this.epochMillis == null && this.timestamp != null) {
            this.epochMillis = this.timestamp.atZone(ZoneId.of(this.timezone))
                .toInstant().toEpochMilli();
        }
    }
    
    // Getters
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    public Long getEpochMillis() {
        return epochMillis;
    }
    
    // Setters
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
    
    public void setEpochMillis(Long epochMillis) {
        this.epochMillis = epochMillis;
    }
    
    public static TimestampInfoBuilder builder() {
        return new TimestampInfoBuilder();
    }
    
    public static class TimestampInfoBuilder {
        private LocalDateTime timestamp;
        private String timezone;
        private Long epochMillis;
        
        public TimestampInfoBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public TimestampInfoBuilder timezone(String timezone) {
            this.timezone = timezone;
            return this;
        }
        
        public TimestampInfoBuilder epochMillis(Long epochMillis) {
            this.epochMillis = epochMillis;
            return this;
        }
        
        public TimestampInfo build() {
            return new TimestampInfo(this);
        }
    }
}

