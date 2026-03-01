package com.library.management.service;

import com.library.management.dto.RegisterRequest;
import com.library.management.model.Role;
import com.library.management.model.User;
import com.library.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * =====================================================================
 * UserService - Business logic for user operations
 * =====================================================================
 *
 * WHAT IS A SERVICE?
 * The Service layer contains the BUSINESS LOGIC of our application.
 * It sits between the Controller (receives requests) and Repository (talks to
 * DB).
 *
 * Controller -> Service -> Repository -> Database
 * (receives) (processes) (queries) (stores)
 *
 * WHY A SEPARATE SERVICE LAYER?
 * 1. Keeps controllers thin (controllers only handle HTTP stuff)
 * 2. Business logic is reusable (multiple controllers can use the same service)
 * 3. Easier to test (we can test business logic without HTTP)
 * 4. Clean separation of concerns
 */
@Service // Marks this as a Spring-managed service bean
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * PasswordEncoder encrypts passwords before saving to the database.
     * We use BCrypt, which is a one-way hash:
     * "password123" ->
     * "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
     *
     * You CANNOT convert the hash back to the original password.
     * Spring Security compares hashed passwords during login.
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Register a new user (always as a MEMBER role).
     *
     * STEPS:
     * 1. Check if the username already exists
     * 2. Create a new User object
     * 3. Encrypt the password (NEVER store plain text!)
     * 4. Save to the database
     *
     * @param request the registration data from the client
     * @return the saved User object
     * @throws RuntimeException if username is already taken
     */
    public User registerUser(RegisterRequest request) {
        // Step 1: Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username '" + request.getUsername() + "' is already taken!");
        }

        // Step 2: Create new User object
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Step 3: Encrypt password!
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setRole(Role.ROLE_MEMBER); // New users are always MEMBER

        // Step 4: Save to database and return
        return userRepository.save(user);
    }
}
