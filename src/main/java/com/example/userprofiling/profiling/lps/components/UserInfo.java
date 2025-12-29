package com.example.userprofiling.profiling.lps.components;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;

public class UserInfo {
    
    @JsonProperty("userId")
    private Long userId;
    
    @JsonProperty("userName")
    private String userName;
    
    @JsonProperty("userEmail")
    private String userEmail;
    
    @JsonProperty("sessionId")
    private String sessionId;
    
    @JsonProperty("userAttributes")
    private Map<String, String> userAttributes;
    
    // Default constructor
    public UserInfo() {
        this.userAttributes = new HashMap<>();
    }
    
    // Constructor with builder
    private UserInfo(UserInfoBuilder builder) {
        this.userId = builder.userId;
        this.userName = builder.userName;
        this.userEmail = builder.userEmail;
        this.sessionId = builder.sessionId;
        this.userAttributes = builder.userAttributes != null ? builder.userAttributes : new HashMap<>();
    }
    
    // Getters
    public Long getUserId() {
        return userId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public String getUserEmail() {
        return userEmail;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public Map<String, String> getUserAttributes() {
        return userAttributes;
    }
    
    // Setters
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    public void setUserAttributes(Map<String, String> userAttributes) {
        this.userAttributes = userAttributes;
    }
    
    public static UserInfoBuilder builder() {
        return new UserInfoBuilder();
    }
    
    public static class UserInfoBuilder {
        private Long userId;
        private String userName;
        private String userEmail;
        private String sessionId;
        private Map<String, String> userAttributes;
        
        public UserInfoBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }
        
        public UserInfoBuilder userName(String userName) {
            this.userName = userName;
            return this;
        }
        
        public UserInfoBuilder userEmail(String userEmail) {
            this.userEmail = userEmail;
            return this;
        }
        
        public UserInfoBuilder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }
        
        public UserInfoBuilder userAttributes(Map<String, String> userAttributes) {
            this.userAttributes = userAttributes;
            return this;
        }
        
        public UserInfoBuilder addAttribute(String key, String value) {
            if (this.userAttributes == null) {
                this.userAttributes = new HashMap<>();
            }
            this.userAttributes.put(key, value);
            return this;
        }
        
        public UserInfo build() {
            return new UserInfo(this);
        }
    }
}

