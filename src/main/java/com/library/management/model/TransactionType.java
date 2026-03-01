package com.library.management.model;

/**
 * =====================================================================
 * TransactionType ENUM - Types of book transactions
 * =====================================================================
 *
 * In a library, there are two main things you can do with a book:
 *
 * CHECKOUT -> You take the book home (borrow it)
 * RESERVATION -> You reserve a book that's currently unavailable
 *
 * REAL-LIFE ANALOGY:
 * Think of it like a restaurant:
 * - CHECKOUT = "I'll take this dish to go" (you take the book)
 * - RESERVATION = "Please save me a table for tomorrow" (book is reserved for
 * later)
 */
public enum TransactionType {

    CHECKOUT, // Member is borrowing the book
    RESERVATION // Member is reserving the book for later
}
