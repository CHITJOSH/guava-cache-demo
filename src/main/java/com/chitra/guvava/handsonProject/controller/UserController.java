package com.chitra.guvava.handsonProject.controller;

import com.chitra.guvava.handsonProject.entities.User;
import com.chitra.guvava.handsonProject.services.CacheService;
import com.mongodb.DuplicateKeyException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final CacheService cacheService;

    public UserController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return cacheService.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable String id) throws Exception {
        return cacheService.getUser(id);
    }

    @PostMapping
    public ResponseEntity<String> addUser(@RequestBody User user) {
        try {
            User saved = cacheService.saveUser(user);
            if (saved != null) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("User created successfully with ID: " + saved.getId());
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Email already exists!");
            }
        }
        catch (Exception e) {
            logger.error("Unexpected error saving user", e); // ✅ log stacktrace
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong!");
        }
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable String id) {
        cacheService.deleteUser(id);
    }
}

