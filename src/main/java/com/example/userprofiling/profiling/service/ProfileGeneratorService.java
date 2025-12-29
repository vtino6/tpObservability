package com.example.userprofiling.profiling.service;

import com.example.userprofiling.entity.User;
import com.example.userprofiling.profiling.OperationLog;
import com.example.userprofiling.profiling.OperationType;
import com.example.userprofiling.profiling.ProfileStatistics;
import com.example.userprofiling.profiling.ProfileType;
import com.example.userprofiling.profiling.UserProfile;
import com.example.userprofiling.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

// generates profiles from logs
@Service
public class ProfileGeneratorService {
    
    private static final Logger log = LoggerFactory.getLogger(ProfileGeneratorService.class);
    private static final String OPERATIONS_LOG_FILE = "logs/user-operations.json";
    private static final String PROFILES_DIR = "profiles";
    private final ObjectMapper objectMapper;
    
    @Autowired
    private UserRepository userRepository;
    
    public ProfileGeneratorService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        this.objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        try {
            Path profilesDir = Paths.get(PROFILES_DIR);
            if (!Files.exists(profilesDir)) {
                Files.createDirectories(profilesDir);
            }
        } catch (IOException e) {
            LoggerFactory.getLogger(ProfileGeneratorService.class)
                .error("Failed to create profiles directory", e);
        }
    }
    
    /**
     * Generate profiles for all users based on their operation logs
     * Runs every hour automatically
     * Initial delay of 5 minutes to avoid interfering with startup
     */
    @Scheduled(fixedRate = 3600000, initialDelay = 300000) // 1 hour, start after 5 minutes
    public void generateProfilesScheduled() {
        log.info("Starting scheduled profile generation");
        generateAllProfiles();
    }
    
    /**
     * Manually trigger profile generation
     */
    public void generateAllProfiles() {
        try {
            if (!Files.exists(Paths.get(OPERATIONS_LOG_FILE))) {
                log.warn("Operations log file not found: {}", OPERATIONS_LOG_FILE);
                return;
            }
            
            // Read all operation logs
            List<OperationLog> allLogs = readOperationLogs();
            
            if (allLogs.isEmpty()) {
                log.info("No operation logs found");
                return;
            }
            
            // Group logs by user
            Map<Long, List<OperationLog>> logsByUser = allLogs.stream()
                .filter(log -> log.getUserId() != null)
                .collect(Collectors.groupingBy(OperationLog::getUserId));
            
            // Generate profile for each user
            for (Map.Entry<Long, List<OperationLog>> entry : logsByUser.entrySet()) {
                Long userId = entry.getKey();
                List<OperationLog> userLogs = entry.getValue();
                
                try {
                    UserProfile profile = generateProfileForUser(userId, userLogs);
                    saveProfile(profile);
                    log.info("Generated profile for user {}", userId);
                } catch (Exception e) {
                    log.error("Error generating profile for user {}", userId, e);
                }
            }
            
            log.info("Profile generation completed for {} users", logsByUser.size());
        } catch (Exception e) {
            log.error("Error during profile generation", e);
        }
    }
    
    /**
     * Generate profile for a specific user
     */
    public UserProfile generateProfileForUser(Long userId, List<OperationLog> userLogs) {
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        
        // Get user info from database
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            profile.setUserInfo(userOpt.get());
        }
        
        // Calculate statistics
        ProfileStatistics stats = calculateStatistics(userLogs);
        profile.setStatistics(stats);
        
        // Determine profile type
        ProfileType profileType = determineProfileType(stats, userLogs);
        profile.setProfileType(profileType);
        
        // Operation breakdown
        Map<String, Integer> operationBreakdown = calculateOperationBreakdown(userLogs);
        profile.setOperationBreakdown(operationBreakdown);
        
        profile.setProfileGeneratedAt(LocalDateTime.now());
        
        return profile;
    }
    
    private ProfileStatistics calculateStatistics(List<OperationLog> logs) {
        ProfileStatistics stats = new ProfileStatistics();
        
        int readOps = 0, writeOps = 0, searchOps = 0;
        List<Double> productPrices = new ArrayList<>();
        Map<String, Integer> methodCounts = new HashMap<>();
        LocalDateTime firstActivity = null;
        LocalDateTime lastActivity = null;
        
        for (OperationLog log : logs) {
            // Count operations
            if (log.getOperationType() == OperationType.READ) {
                readOps++;
            } else if (log.getOperationType() == OperationType.WRITE) {
                writeOps++;
            } else if (log.getOperationType() == OperationType.SEARCH) {
                searchOps++;
            }
            
            // Track product prices for search operations
            if (log.getProductPrice() != null) {
                productPrices.add(log.getProductPrice());
            }
            
            // Track method frequency
            String methodName = log.getMethodName();
            methodCounts.put(methodName, methodCounts.getOrDefault(methodName, 0) + 1);
            
            // Track activity dates
            LocalDateTime timestamp = log.getTimestamp();
            if (firstActivity == null || timestamp.isBefore(firstActivity)) {
                firstActivity = timestamp;
            }
            if (lastActivity == null || timestamp.isAfter(lastActivity)) {
                lastActivity = timestamp;
            }
        }
        
        stats.setTotalOperations(logs.size());
        stats.setReadOperations(readOps);
        stats.setWriteOperations(writeOps);
        stats.setSearchOperations(searchOps);
        
        // Calculate read/write ratio
        if (writeOps > 0) {
            stats.setReadWriteRatio((double) readOps / writeOps);
        } else {
            stats.setReadWriteRatio(readOps > 0 ? Double.MAX_VALUE : 0.0);
        }
        
        // Product price statistics
        if (!productPrices.isEmpty()) {
            stats.setMostExpensiveProductSearched(
                productPrices.stream().max(Double::compare).orElse(null)
            );
            stats.setAverageProductPriceSearched(
                productPrices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0)
            );
        }
        
        // Most frequent operation
        if (!methodCounts.isEmpty()) {
            stats.setMostFrequentOperation(
                methodCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("unknown")
            );
        }
        
        stats.setFirstActivity(firstActivity);
        stats.setLastActivity(lastActivity);
        
        // Calculate active days
        if (firstActivity != null && lastActivity != null) {
            long days = ChronoUnit.DAYS.between(firstActivity, lastActivity) + 1;
            stats.setActiveDays(days);
        }
        
        return stats;
    }
    
    private ProfileType determineProfileType(ProfileStatistics stats, List<OperationLog> logs) {
        // Price searcher profile (searched for expensive products)
        if (stats.getMostExpensiveProductSearched() != null && 
            stats.getMostExpensiveProductSearched() > 500.0) {
            return ProfileType.PRICE_SEARCHER;
        }
        
        // Read-heavy profile
        if (stats.getReadWriteRatio() >= 2.0) {
            return ProfileType.READ_HEAVY;
        }
        
        // Write-heavy profile
        if (stats.getReadWriteRatio() <= 0.5 && stats.getWriteOperations() > 0) {
            return ProfileType.WRITE_HEAVY;
        }
        
        // Balanced profile
        return ProfileType.BALANCED;
    }
    
    private Map<String, Integer> calculateOperationBreakdown(List<OperationLog> logs) {
        return logs.stream()
            .collect(Collectors.groupingBy(
                OperationLog::getMethodName,
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
            ));
    }
    
    private List<OperationLog> readOperationLogs() {
        List<OperationLog> logs = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(OPERATIONS_LOG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    OperationLog log = objectMapper.readValue(line, OperationLog.class);
                    logs.add(log);
                } catch (Exception e) {
                    log.warn("Failed to parse log line: {}", line, e);
                }
            }
        } catch (IOException e) {
            log.error("Error reading operation logs", e);
        }
        
        return logs;
    }
    
    private void saveProfile(UserProfile profile) {
        try {
            String filename = String.format("%s/user-%d-profile.json", PROFILES_DIR, profile.getUserId());
            Path profilePath = Paths.get(filename);
            
            String json = objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(profile);
            
            Files.write(profilePath, json.getBytes());
            log.debug("Saved profile to {}", filename);
        } catch (IOException e) {
            log.error("Error saving profile for user {}", profile.getUserId(), e);
        }
    }
    
    /**
     * Get profile for a specific user
     */
    public UserProfile getProfile(Long userId) {
        try {
            String filename = String.format("%s/user-%d-profile.json", PROFILES_DIR, userId);
            Path profilePath = Paths.get(filename);
            
            if (!Files.exists(profilePath)) {
                return null;
            }
            
            String json = new String(Files.readAllBytes(profilePath));
            return objectMapper.readValue(json, UserProfile.class);
        } catch (IOException e) {
            log.error("Error reading profile for user {}", userId, e);
            return null;
        }
    }
}

