package com.chitra.guvava.handsonProject.services;

import com.chitra.guvava.handsonProject.entities.User;
import com.chitra.guvava.handsonProject.repository.UserRepository;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.CacheLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CacheService {

    private final UserRepository userRepository;

    private static final Logger logger = LoggerFactory.getLogger(CacheService.class);
    private final LoadingCache<String, User> userCache;

    public CacheService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.userCache = CacheBuilder.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(10, TimeUnit.SECONDS)
                .build(new CacheLoader<String, User>() {
                    @Override
                    public User load(String id) {
                        User user = userRepository.findById(id).orElse(null);
                        if (user != null) user.setSource("DB");
                        return user;
                    }
                });
    }

    public User getUser(String id) throws Exception {
        User user = userCache.getIfPresent(id); // check cache first
        if (user != null) {
            user.setSource("CACHE");
            return user;
        }
        // Not in cache, so load manually
        user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setSource("DB");
            userCache.put(id, user);
        }
        return user;
    }

    public User saveUser(User user) {
        try {
            User saved = userRepository.save(user);
            saved.setSource("DB");
            userCache.put(saved.getId(), saved);
            return saved;
        } catch (DuplicateKeyException e) {
            logger.warn("Duplicate email attempted: {}", user.getEmail());
            return null; // ✅ return null instead of letting it bubble
        }
    }

    public void deleteUser(String id) {
        userRepository.deleteById(id);
        userCache.invalidate(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
