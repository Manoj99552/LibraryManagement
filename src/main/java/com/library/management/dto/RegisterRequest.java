package com.library.management.dto;

/**
 * =====================================================================
 * RegisterRequest DTO - Data sent when a new user registers
 * =====================================================================
 *
 * EXAMPLE JSON:
 * {
 * "username": "john",
 * "password": "password123",
 * "fullName": "John Doe",
 * "email": "john@example.com"
 * }
 *
 * NOTE: We do NOT include "role" here because new registrations
 * are always MEMBER by default. Only an admin can create LIBRARIAN accounts.
 */
public class RegisterRequest {

    private String username;
    private String password;
    private String fullName;
    private String email;

    // ---- Getters and Setters ----

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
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
}
