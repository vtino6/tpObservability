package com.example.userprofiling.profiling.lps.constructor;

import com.example.userprofiling.entity.User;
import com.example.userprofiling.profiling.ProfileStatistics;
import com.example.userprofiling.profiling.ProfileType;
import com.example.userprofiling.profiling.UserProfile;
import com.example.userprofiling.profiling.lps.LogEntry;
import com.example.userprofiling.profiling.lps.components.ResultInfo;
import com.example.userprofiling.profiling.lps.components.TimestampInfo;
import com.example.userprofiling.profiling.lps.components.UserInfo;
import com.example.userprofiling.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

// builds user profiles from log entries
@Component
public class ProfileConstructor {
    
    private static final Logger log = LoggerFactory.getLogger(ProfileConstructor.class);
    private final ObjectMapper objectMapper;
    
    @Autowired
    private UserRepository userRepository;
    
    public ProfileConstructor() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        this.objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.configure(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        this.objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }
    
    /**
     * Construct profiles for all users from log entries
     */
    public Map<Long, UserProfile> constructProfiles(List<LogEntry> logEntries) {
        log.info("Constructing profiles from {} log entries", logEntries.size());
        
        // Group entries by user
        Map<Long, List<LogEntry>> entriesByUser = logEntries.stream()
            .filter(e -> e.getUser() != null && e.getUser().getUserId() != null)
            .collect(Collectors.groupingBy(
                e -> e.getUser().getUserId()
            ));
        
        log.info("Found {} unique users in logs", entriesByUser.size());
        
        // Construct profile for each user
        Map<Long, UserProfile> profiles = new HashMap<>();
        for (Map.Entry<Long, List<LogEntry>> entry : entriesByUser.entrySet()) {
            try {
                UserProfile profile = constructProfile(entry.getKey(), entry.getValue());
                profiles.put(entry.getKey(), profile);
                log.debug("Constructed profile for user {}", entry.getKey());
            } catch (Exception e) {
                log.error("Error constructing profile for user {}", entry.getKey(), e);
            }
        }
        
        log.info("Successfully constructed {} profiles", profiles.size());
        return profiles;
    }
    
    /**
     * Construct profile for a specific user
     */
    public UserProfile constructProfile(Long userId, List<LogEntry> entries) {
        log.debug("Constructing profile for user {} from {} entries", userId, entries.size());
        
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        
        // Extract user info from first entry or database
        User userEntity = extractUserEntity(userId, entries);
        if (userEntity != null) {
            profile.setUserInfo(userEntity);
        }
        
        // Calculate statistics from log entries
        ProfileStatistics stats = calculateStatistics(entries);
        profile.setStatistics(stats);
        
        // Determine profile type
        ProfileType profileType = determineProfileType(stats, entries);
        profile.setProfileType(profileType);
        
        // Operation breakdown
        Map<String, Integer> breakdown = calculateOperationBreakdown(entries);
        profile.setOperationBreakdown(breakdown);
        
        profile.setProfileGeneratedAt(LocalDateTime.now());
        
        return profile;
    }
    
    /**
     * Extract user entity from database or log entries
     */
    private User extractUserEntity(Long userId, List<LogEntry> entries) {
        // Try database first
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            return userOpt.get();
        }
        
        // Fallback to log entry
        if (!entries.isEmpty()) {
            UserInfo userInfo = entries.get(0).getUser();
            if (userInfo != null) {
                User user = new User();
                user.setId(userId);
                user.setName(userInfo.getUserName());
                user.setEmail(userInfo.getUserEmail() != null ? userInfo.getUserEmail() : "");
                // Age and password not available from logs
                return user;
            }
        }
        
        return null;
    }
    
    /**
     * Calculate statistics from log entries
     */
    private ProfileStatistics calculateStatistics(List<LogEntry> entries) {
        ProfileStatistics stats = new ProfileStatistics();
        
        int readOps = 0, writeOps = 0, searchOps = 0;
        List<Double> productPrices = new ArrayList<>();
        Map<String, Integer> methodCounts = new HashMap<>();
        LocalDateTime firstActivity = null;
        LocalDateTime lastActivity = null;
        
        for (LogEntry entry : entries) {
            // Extract timestamp
            TimestampInfo timestamp = entry.getTimestamp();
            if (timestamp != null && timestamp.getTimestamp() != null) {
                LocalDateTime entryTime = timestamp.getTimestamp();
                if (firstActivity == null || entryTime.isBefore(firstActivity)) {
                    firstActivity = entryTime;
                }
                if (lastActivity == null || entryTime.isAfter(lastActivity)) {
                    lastActivity = entryTime;
                }
            }
            
            // Count operations by type
            String eventType = null;
            if (entry.getEvent() != null) {
                eventType = entry.getEvent().getEventType();
            } else if (entry.getAction() != null && entry.getAction().getOperationType() != null) {
                eventType = entry.getAction().getOperationType().name();
            }
            
            if ("READ".equals(eventType)) {
                readOps++;
            } else if ("WRITE".equals(eventType)) {
                writeOps++;
            } else if ("SEARCH".equals(eventType)) {
                searchOps++;
            }
            
            // Extract product price
            ResultInfo result = entry.getResult();
            if (result != null) {
                Double price = result.getProductPrice();
                if (price != null && price > 0) {
                    productPrices.add(price);
                }
            }
            
            // Count method calls
            if (entry.getAction() != null && entry.getAction().getMethodName() != null) {
                String methodName = entry.getAction().getMethodName();
                methodCounts.put(methodName, methodCounts.getOrDefault(methodName, 0) + 1);
            }
        }
        
        // Set statistics
        stats.setReadOperations(readOps);
        stats.setWriteOperations(writeOps);
        stats.setSearchOperations(searchOps);
        stats.setTotalOperations(entries.size());
        stats.setFirstActivity(firstActivity);
        stats.setLastActivity(lastActivity);
        
        // Calculate read/write ratio
        if (writeOps > 0) {
            stats.setReadWriteRatio((double) readOps / writeOps);
        } else if (readOps > 0) {
            stats.setReadWriteRatio(Double.MAX_VALUE); // All reads, no writes
        } else {
            stats.setReadWriteRatio(0.0);
        }
        
        // Calculate active days
        if (firstActivity != null && lastActivity != null) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(firstActivity, lastActivity) + 1;
            stats.setActiveDays(days);
        }
        
        // Calculate price statistics
        if (!productPrices.isEmpty()) {
            stats.setMostExpensiveProductSearched(
                productPrices.stream().max(Double::compare).orElse(0.0)
            );
            stats.setAverageProductPriceSearched(
                productPrices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0)
            );
        }
        
        // Most frequently called method
        if (!methodCounts.isEmpty()) {
            String mostFrequentMethod = methodCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
            stats.setMostFrequentOperation(mostFrequentMethod);
        }
        
        return stats;
    }
    
    /**
     * Determine profile type based on statistics and entries
     */
    private ProfileType determineProfileType(ProfileStatistics stats, List<LogEntry> entries) {
        int readOps = stats.getReadOperations();
        int writeOps = stats.getWriteOperations();
        int searchOps = stats.getSearchOperations();
        
        // PRICE_SEARCHER: Searched for expensive products
        if (stats.getMostExpensiveProductSearched() != null && 
            stats.getMostExpensiveProductSearched() > 50.0) {
            // Check if user frequently searches for expensive products
            long expensiveSearches = entries.stream()
                .filter(e -> e.getResult() != null && e.getResult().getProductPrice() != null)
                .filter(e -> e.getResult().getProductPrice() > 50.0)
                .count();
            
            if (expensiveSearches >= 5) {
                return ProfileType.PRICE_SEARCHER;
            }
        }
        
        // READ_HEAVY: Read operations dominate
        if (readOps > writeOps * 2 && readOps > searchOps * 2) {
            return ProfileType.READ_HEAVY;
        }
        
        // WRITE_HEAVY: Write operations dominate
        if (writeOps > readOps * 2 && writeOps > searchOps * 2) {
            return ProfileType.WRITE_HEAVY;
        }
        
        // BALANCED: Mixed operations
        return ProfileType.BALANCED;
    }
    
    /**
     * Calculate operation breakdown by method name
     */
    private Map<String, Integer> calculateOperationBreakdown(List<LogEntry> entries) {
        return entries.stream()
            .filter(e -> e.getAction() != null && e.getAction().getMethodName() != null)
            .collect(Collectors.groupingBy(
                e -> e.getAction().getMethodName(),
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
            ));
    }
    
    /**
     * Save profile to JSON file
     */
    public void saveProfile(UserProfile profile, String outputDir) {
        try {
            java.nio.file.Path profilesDir = java.nio.file.Paths.get(outputDir);
            if (!java.nio.file.Files.exists(profilesDir)) {
                java.nio.file.Files.createDirectories(profilesDir);
            }
            
            String filename = String.format("%s/user-%d-profile.json", outputDir, profile.getUserId());
            
            // Configure ObjectMapper to handle circular references and LocalDateTime
            objectMapper.configure(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
            objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            
            String json = objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(profile);
            
            java.nio.file.Files.write(java.nio.file.Paths.get(filename), json.getBytes());
            log.info("Saved profile to {}", filename);
        } catch (Exception e) {
            log.error("Error saving profile for user {}: {}", profile.getUserId(), e.getMessage(), e);
        }
    }
    
    /**
     * Save all profiles to JSON files
     */
    public void saveAllProfiles(Map<Long, UserProfile> profiles, String outputDir) {
        log.info("Saving {} profiles to {}", profiles.size(), outputDir);
        for (UserProfile profile : profiles.values()) {
            saveProfile(profile, outputDir);
        }
        log.info("Successfully saved all profiles");
    }
}

