package com.library.management.service;

import com.library.management.model.User;
import com.library.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * =====================================================================
 * CustomUserDetailsService - Connects Spring Security to our database
 * =====================================================================
 *
 * WHAT DOES THIS CLASS DO?
 * When a user sends a request with Basic Auth (username:password),
 * Spring Security needs to:
 * 1. Find the user in the database
 * 2. Get their stored password
 * 3. Compare it with the password sent in the request
 *
 * This class handles STEP 1: "Find the user in the database."
 *
 * HOW IT WORKS:
 * 1. User sends request with Authorization header: Basic am9objpwYXNz
 * 2. Spring Security decodes this to: username="john", password="pass"
 * 3. Spring Security calls loadUserByUsername("john") in THIS class
 * 4. We search the database for "john"
 * 5. If found, we return the User object (which has the hashed password)
 * 6. Spring Security compares the passwords automatically
 * 7. If they match -> request is allowed!
 * 8. If they don't match -> 401 Unauthorized!
 *
 * REAL-LIFE ANALOGY:
 * Think of this as a receptionist at a hotel:
 * - Guest says: "I'm John, room 205"
 * - Receptionist checks the guest list (database)
 * - If John is on the list -> "Welcome, Mr. John!"
 * - If not -> "Sorry, we don't have a reservation for you."
 */
@Service // Marks this as a Spring-managed service component
public class CustomUserDetailsService implements UserDetailsService {

    // Inject the UserRepository to access the database
    @Autowired
    private UserRepository userRepository;

    /**
     * Load a user from the database by username.
     * This method is called AUTOMATICALLY by Spring Security during authentication.
     *
     * @param username the username sent in the request
     * @return UserDetails object (our User class implements UserDetails)
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Search for the user in the database
        // If not found, throw an exception (Spring Security will return 401)
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with username: " + username));
    }
}
