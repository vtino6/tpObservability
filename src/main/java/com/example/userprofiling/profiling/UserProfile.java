package com.example.userprofiling.profiling;

import com.example.userprofiling.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.Map;

public class UserProfile {
    private Long userId;
    private User userInfo;
    private ProfileType profileType;
    private ProfileStatistics statistics;
    private Map<String, Integer> operationBreakdown;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime profileGeneratedAt;
    private String profileVersion;

    public UserProfile() {
        this.profileVersion = "1.0";
        this.profileGeneratedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public User getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(User userInfo) {
        this.userInfo = userInfo;
    }

    public ProfileType getProfileType() {
        return profileType;
    }

    public void setProfileType(ProfileType profileType) {
        this.profileType = profileType;
    }

    public ProfileStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(ProfileStatistics statistics) {
        this.statistics = statistics;
    }

    public Map<String, Integer> getOperationBreakdown() {
        return operationBreakdown;
    }

    public void setOperationBreakdown(Map<String, Integer> operationBreakdown) {
        this.operationBreakdown = operationBreakdown;
    }

    public LocalDateTime getProfileGeneratedAt() {
        return profileGeneratedAt;
    }

    public void setProfileGeneratedAt(LocalDateTime profileGeneratedAt) {
        this.profileGeneratedAt = profileGeneratedAt;
    }

    public String getProfileVersion() {
        return profileVersion;
    }

    public void setProfileVersion(String profileVersion) {
        this.profileVersion = profileVersion;
    }
}

