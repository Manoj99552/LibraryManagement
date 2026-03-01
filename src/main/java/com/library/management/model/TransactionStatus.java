package com.library.management.model;

/**
 * =====================================================================
 * TransactionStatus ENUM - The current state of a transaction
 * =====================================================================
 *
 * Every transaction (checkout or reservation) goes through states:
 *
 * ACTIVE -> The transaction is currently in progress
 * (book is borrowed and not yet returned, or reservation is pending)
 * COMPLETED -> The transaction is done
 * (book has been returned, or reserved book has been picked up)
 * CANCELLED -> The transaction was cancelled
 * (member cancelled their reservation)
 *
 * REAL-LIFE ANALOGY:
 * Think of an online order:
 * - ACTIVE = "Your order is being prepared" (in progress)
 * - COMPLETED = "Your order has been delivered" (done)
 * - CANCELLED = "You cancelled your order" (cancelled)
 */
public enum TransactionStatus {

    ACTIVE, // Transaction is currently in progress
    COMPLETED, // Transaction is completed (book returned / reservation fulfilled)
    CANCELLED // Transaction was cancelled
}
