package com.library.management.repository;

import com.library.management.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * =====================================================================
 * UserRepository - Database operations for the User entity
 * =====================================================================
 *
 * WHAT IS A REPOSITORY?
 * A Repository is the layer that talks to the DATABASE.
 * Think of it as a "database assistant" - you ask it to find, save,
 * update, or delete data, and it handles all the SQL for you.
 *
 * WHAT IS JpaRepository?
 * JpaRepository is a Spring Data interface that gives us MANY
 * database operations FOR FREE, without writing any SQL:
 *
 * Built-in methods we get automatically:
 * - save(user) -> INSERT or UPDATE a user
 * - findById(id) -> SELECT * FROM users WHERE id = ?
 * - findAll() -> SELECT * FROM users
 * - deleteById(id) -> DELETE FROM users WHERE id = ?
 * - count() -> SELECT COUNT(*) FROM users
 * - existsById(id) -> Check if a user exists
 *
 * CUSTOM METHODS:
 * We can also define custom finder methods just by naming them correctly!
 * Spring Data JPA reads the method name and generates the SQL automatically.
 *
 * Example: findByUsername(String username)
 * Spring generates: SELECT * FROM users WHERE username = ?
 *
 * WHY Optional<User>?
 * Optional means the result might or might not exist.
 * - Optional.of(user) = user was found
 * - Optional.empty() = user was NOT found
 * This prevents NullPointerException!
 */
@Repository // Marks this as a Spring-managed repository component
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their username.
     * Spring Data JPA automatically generates: SELECT * FROM users WHERE username =
     * ?
     *
     * Used during login: Spring Security calls this to find the user
     * and verify their password.
     *
     * @param username the username to search for
     * @return Optional containing the User if found, empty if not found
     */
    Optional<User> findByUsername(String username);

    /**
     * Check if a username already exists in the database.
     * Spring Data JPA generates: SELECT COUNT(*) > 0 FROM users WHERE username = ?
     *
     * Used during registration: Before creating a new user, we check
     * if the username is already taken.
     *
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    boolean existsByUsername(String username);
}
