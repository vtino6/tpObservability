package com.example.userprofiling.controller;

import com.example.userprofiling.entity.User;
import com.example.userprofiling.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        log.info("Received request to create user with email: {}", user.getEmail());
        
        if (user.getId() != null) {
            org.slf4j.MDC.put("userId", user.getId().toString());
            org.slf4j.MDC.put("userName", user.getName());
        }
        
        User createdUser = userService.createUser(user);
        
        org.slf4j.MDC.put("userId", createdUser.getId().toString());
        org.slf4j.MDC.put("userName", createdUser.getName());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }
    
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("Received request to get all users");
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        log.info("Received request to get user with ID: {}", id);
        User user = userService.getUserById(id);
        
        org.slf4j.MDC.put("userId", user.getId().toString());
        org.slf4j.MDC.put("userName", user.getName());
        
        return ResponseEntity.ok(user);
    }
}

