package com.library.management.model;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * =====================================================================
 * User ENTITY - Represents a user (Librarian or Member) in the library
 * =====================================================================
 *
 * WHAT IS AN ENTITY?
 * An Entity is a Java class that maps to a DATABASE TABLE.
 * Each FIELD in this class becomes a COLUMN in the table.
 * Each OBJECT of this class becomes a ROW in the table.
 *
 * Java Class <--> Database Table
 * Field <--> Column
 * Object <--> Row
 *
 * WHAT IS UserDetails?
 * UserDetails is a Spring Security interface.
 * By implementing it, we tell Spring Security:
 * "Hey, THIS is how our users look. Use these fields for login."
 *
 * Spring Security needs to know:
 * - What is the username? -> getUsername()
 * - What is the password? -> getPassword()
 * - What roles/permissions does this user have? -> getAuthorities()
 *
 * DATABASE TABLE CREATED:
 * +----+----------+----------+-----------+------------------+---------------+
 * | id | username | password | full_name | email | role |
 * +----+----------+----------+-----------+------------------+---------------+
 * | 1 | admin | $2a$... | Admin | admin@lib.com | ROLE_LIBRARIAN|
 * | 2 | john | $2a$... | John Doe | john@example.com | ROLE_MEMBER |
 * +----+----------+----------+-----------+------------------+---------------+
 */
@Entity // Tells JPA: "This class maps to a database table"
@Table(name = "users") // The table name in the database will be "users"
public class User implements UserDetails {

    /**
     * PRIMARY KEY - Unique identifier for each user.
     * 
     * @Id tells JPA this is the primary key.
     * @GeneratedValue(IDENTITY) means the database auto-generates this value (1, 2,
     *                           3...).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Username for login.
     * 
     * @Column(unique = true) means no two users can have the same username.
     *                nullable = false means this field is REQUIRED.
     */
    @Column(unique = true, nullable = false)
    private String username;

    /**
     * Password for login.
     * This will be stored as a HASHED value (e.g., $2a$10$...) using BCrypt.
     * We NEVER store plain-text passwords!
     */
    @Column(nullable = false)
    private String password;

    /**
     * Full name of the user (e.g., "John Doe").
     */
    @Column(nullable = false)
    private String fullName;

    /**
     * Email address of the user.
     */
    private String email;

    /**
     * Role of the user: ROLE_LIBRARIAN or ROLE_MEMBER.
     * 
     * @Enumerated(STRING) stores the enum as text in the database (not a number).
     *                     This makes the database more readable.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // =====================================================================
    // CONSTRUCTORS
    // =====================================================================

    /**
     * Default constructor - Required by JPA.
     * JPA needs this empty constructor to create User objects from database rows.
     */
    public User() {
    }

    /**
     * Parameterized constructor - Used when we create users in our code.
     */
    public User(String username, String password, String fullName, String email, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    // =====================================================================
    // UserDetails INTERFACE METHODS (Required by Spring Security)
    // =====================================================================

    /**
     * Returns the user's permissions/roles.
     * Spring Security uses this to check if a user can access a particular
     * endpoint.
     *
     * For example, if role = ROLE_LIBRARIAN, this returns a list containing
     * "ROLE_LIBRARIAN".
     * Then in SecurityConfig, we can say: "Only ROLE_LIBRARIAN can access
     * /api/books POST"
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Convert our Role enum to a Spring Security GrantedAuthority
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    /**
     * The following methods control account status.
     * We return true for all of them because we don't implement
     * account locking/expiration in this beginner project.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true; // Account never expires
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Account is never locked
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Password never expires
    }

    @Override
    public boolean isEnabled() {
        return true; // Account is always enabled
    }

    // =====================================================================
    // GETTERS AND SETTERS
    // =====================================================================
    // These methods allow other classes to read and modify the fields.
    // This is a Java convention called "encapsulation" - fields are private,
    // but accessible through public getter/setter methods.

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
