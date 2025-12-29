package com.example.userprofiling.profiling.lps.service;

import com.example.userprofiling.profiling.UserProfile;
import com.example.userprofiling.profiling.lps.LogEntry;
import com.example.userprofiling.profiling.lps.constructor.ProfileConstructor;
import com.example.userprofiling.profiling.lps.parser.LogParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// parses logs and builds profiles using lps
@Service
public class LPSProfileService {
    
    private static final Logger log = LoggerFactory.getLogger(LPSProfileService.class);
    private static final String DEFAULT_LOG_FILE = "logs/user-operations.json";
    private static final String DEFAULT_PROFILES_DIR = "profiles";
    
    @Autowired
    private LogParser logParser;
    
    @Autowired
    private ProfileConstructor profileConstructor;
    
    public Map<Long, UserProfile> generateProfilesFromLogs() {
        return generateProfilesFromLogs(DEFAULT_LOG_FILE, DEFAULT_PROFILES_DIR);
    }
    
    public Map<Long, UserProfile> generateProfilesFromLogs(String logFilePath, String profilesDir) {
        log.info("Starting LPS-based profile generation");
        log.info("Parsing logs from: {}", logFilePath);
        
        List<LogEntry> logEntries = logParser.parseLogFile(logFilePath);
        log.info("Parsed {} log entries", logEntries.size());
        
        if (logEntries.isEmpty()) {
            log.warn("No log entries found in {}", logFilePath);
            return Map.of();
        }
        
        // Step 2: Construct profiles from parsed entries
        Map<Long, UserProfile> profiles = profileConstructor.constructProfiles(logEntries);
        log.info("Constructed {} user profiles", profiles.size());
        
        // Step 3: Save profiles to JSON files
        profileConstructor.saveAllProfiles(profiles, profilesDir);
        
        log.info("LPS-based profile generation completed");
        return profiles;
    }
    
    /**
     * Get profile for a specific user
     */
    public UserProfile getProfileForUser(Long userId) {
        log.info("Generating profile for user {} using LPS", userId);
        
        // Parse all logs
        List<LogEntry> logEntries = logParser.parseLogFile(DEFAULT_LOG_FILE);
        
        // Filter entries for this user
        List<LogEntry> userEntries = logEntries.stream()
            .filter(e -> e.getUser() != null && 
                        e.getUser().getUserId() != null && 
                        e.getUser().getUserId().equals(userId))
            .toList();
        
        if (userEntries.isEmpty()) {
            log.warn("No log entries found for user {}", userId);
            return null;
        }
        
        // Construct profile
        return profileConstructor.constructProfile(userId, userEntries);
    }
    
    /**
     * Parse logs without constructing profiles (for analysis)
     */
    public List<LogEntry> parseLogs(String logFilePath) {
        return logParser.parseLogFile(logFilePath);
    }
}

