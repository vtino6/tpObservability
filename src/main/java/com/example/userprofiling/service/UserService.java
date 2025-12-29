package com.example.userprofiling.service;

import com.example.userprofiling.entity.User;
import com.example.userprofiling.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Transactional
    public User createUser(User user) {
        log.info("Creating user with email: {}", user.getEmail());
        log.debug("User details - ID: {}, Name: {}, Age: {}, Email: {}", 
            user.getId(), user.getName(), user.getAge(), user.getEmail());
        
        if (user.getId() != null && userRepository.existsById(user.getId())) {
            log.warn("User with ID {} already exists", user.getId());
            throw new RuntimeException("User with ID " + user.getId() + " already exists");
        }
        
        User savedUser = userRepository.save(user);
        
        log.info("User created successfully with ID: {}", savedUser.getId());
        log.debug("User profiling: User ID={}, Name={}, Age={}, Email={}", 
            savedUser.getId(), savedUser.getName(), savedUser.getAge(), savedUser.getEmail());
        
        return savedUser;
    }
    
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        List<User> users = userRepository.findAll();
        log.debug("Retrieved {} users", users.size());
        return users;
    }
    
    public User getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);
        return userRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("User not found with ID: {}", id);
                return new RuntimeException("User not found with ID: " + id);
            });
    }
}

