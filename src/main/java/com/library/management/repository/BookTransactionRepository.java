package com.library.management.repository;

import com.library.management.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * =====================================================================
 * BookTransactionRepository - Database operations for BookTransaction
 * =====================================================================
 *
 * This repository handles finding and managing checkout/reservation records.
 *
 * SPRING DATA JPA MAGIC:
 * Look at the method names carefully:
 * - findByUserAndBookAndTypeAndStatus(user, book, CHECKOUT, ACTIVE)
 *
 * Spring reads this as:
 * "Find a transaction WHERE user = ? AND book = ? AND type = ? AND status = ?"
 *
 * It generates the SQL automatically! No SQL writing needed.
 */
@Repository
public interface BookTransactionRepository extends JpaRepository<BookTransaction, Long> {

    /**
     * Find a specific active transaction for a user and book.
     *
     * USE CASE - Check-in (return):
     * When a member returns a book, we need to find their ACTIVE CHECKOUT
     * transaction to mark it as COMPLETED.
     *
     * findByUserAndBookAndTypeAndStatus(john, javaBook, CHECKOUT, ACTIVE)
     * -> Returns John's active checkout of "Java Programming"
     *
     * USE CASE - Prevent duplicate checkout:
     * Before a new checkout, we check if the member already has this book.
     *
     * @param user   the user who made the transaction
     * @param book   the book involved
     * @param type   CHECKOUT or RESERVATION
     * @param status ACTIVE, COMPLETED, or CANCELLED
     * @return Optional containing the transaction if found
     */
    Optional<BookTransaction> findByUserAndBookAndTypeAndStatus(
            User user, Book book, TransactionType type, TransactionStatus status);

    /**
     * Find ALL transactions for a specific user.
     *
     * USE CASE: "Show me all my borrowing history"
     * findByUser(john)
     * -> Returns all of John's checkouts and reservations (past and current)
     *
     * @param user the user whose transactions to find
     * @return list of all transactions by this user
     */
    List<BookTransaction> findByUser(User user);
}
