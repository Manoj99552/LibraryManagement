package com.library.management.dto;

/**
 * =====================================================================
 * TransactionRequest DTO - Data sent for checkout/checkin/reservation
 * =====================================================================
 *
 * EXAMPLE JSON:
 * {
 * "bookId": 1
 * }
 *
 * WHY ONLY bookId?
 * The userId comes from the LOGGED-IN user (Spring Security knows who you are).
 * So the client only needs to tell us WHICH BOOK they want to
 * checkout/return/reserve.
 */
public class TransactionRequest {

    private Long bookId;

    // ---- Getters and Setters ----

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
}
