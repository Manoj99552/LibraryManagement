package com.library.management.model;

/**
 * =====================================================================
 * Role ENUM - Defines the types of users in our library system
 * =====================================================================
 *
 * WHAT IS AN ENUM?
 * An enum (enumeration) is a special Java type that represents a FIXED
 * set of constants. Think of it like a dropdown menu - you can only
 * pick from the predefined options.
 *
 * WHY DO WE NEED ROLES?
 * In a real library:
 * - LIBRARIAN: The person who manages the library (adds books, manages users)
 * - MEMBER: A library member who can borrow/return/reserve books
 *
 * Spring Security requires role names to start with "ROLE_" prefix.
 * This is a Spring Security convention.
 *
 * REAL-LIFE ANALOGY:
 * Think of roles like employee badges in a building:
 * - ADMIN badge -> Can access all rooms (Librarian)
 * - EMPLOYEE badge -> Can access common areas only (Member)
 */
public enum Role {

    ROLE_LIBRARIAN, // Can add books, manage the library
    ROLE_MEMBER // Can borrow, return, and reserve books
}
