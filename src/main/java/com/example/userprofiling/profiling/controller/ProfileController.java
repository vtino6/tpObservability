package com.example.userprofiling.profiling.controller;

import com.example.userprofiling.profiling.UserProfile;
import com.example.userprofiling.profiling.service.ProfileGeneratorService;
import com.example.userprofiling.profiling.lps.service.LPSProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {
    
    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);
    
    @Autowired
    private ProfileGeneratorService profileGeneratorService;
    
    @Autowired
    private LPSProfileService lpsProfileService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProfiles() {
        log.info("Fetching all profiles");
        
        // Generate all profiles from logs using LPS
        Map<Long, UserProfile> allProfiles = lpsProfileService.generateProfilesFromLogs();
        
        // Convert to summary list
        List<Map<String, Object>> profiles = allProfiles.values().stream()
            .map(profile -> {
                Map<String, Object> summary = new HashMap<>();
                summary.put("userId", profile.getUserId());
                summary.put("userName", profile.getUserInfo() != null ? profile.getUserInfo().getName() : "Unknown");
                summary.put("profileType", profile.getProfileType() != null ? profile.getProfileType().toString() : "UNKNOWN");
                summary.put("totalOperations", profile.getStatistics() != null ? profile.getStatistics().getTotalOperations() : 0);
                summary.put("profileUrl", "/api/profiles/" + profile.getUserId());
                return summary;
            })
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalProfiles", profiles.size());
        response.put("profiles", profiles);
        response.put("message", "Access individual profiles at /api/profiles/{userId}");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get a specific user's profile by ID
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> getUserProfile(@PathVariable Long userId) {
        log.info("Fetching profile for user {}", userId);
        UserProfile profile = lpsProfileService.getProfileForUser(userId);
        
        if (profile == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(profile);
    }
    
    @PostMapping("/generate")
    public ResponseEntity<String> generateProfiles() {
        log.info("Manually triggering profile generation");
        lpsProfileService.generateProfilesFromLogs();
        return ResponseEntity.ok("Profile generation completed. Access profiles at /api/profiles");
    }
}

