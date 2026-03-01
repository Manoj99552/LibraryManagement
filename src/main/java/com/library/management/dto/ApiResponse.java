package com.library.management.dto;

/**
 * =====================================================================
 * ApiResponse DTO - Standard response format for ALL our APIs
 * =====================================================================
 *
 * Instead of returning different formats from different endpoints,
 * we use this CONSISTENT format for every API response.
 *
 * EXAMPLE SUCCESS RESPONSE:
 * {
 * "success": true,
 * "message": "Book checked out successfully!",
 * "data": { ... book or transaction details ... }
 * }
 *
 * EXAMPLE ERROR RESPONSE:
 * {
 * "success": false,
 * "message": "Book not found with ID: 99",
 * "data": null
 * }
 *
 * WHY USE A STANDARD RESPONSE?
 * The frontend developer always knows:
 * 1. Check "success" to see if the request worked
 * 2. Read "message" for a human-readable description
 * 3. Read "data" for the actual data (book, transaction, list, etc.)
 *
 * WHAT IS <T>?
 * <T> is a GENERIC TYPE. It means "data" can be ANY type:
 * - ApiResponse<Book> -> data is a Book object
 * - ApiResponse<List<Book>> -> data is a list of Books
 * - ApiResponse<BookTransaction> -> data is a transaction object
 * - ApiResponse<String> -> data is a simple string
 */
public class ApiResponse<T> {

    private boolean success; // true = request succeeded, false = request failed
    private String message; // Human-readable message (e.g., "Book added successfully!")
    private T data; // The actual data (can be any type)

    // =====================================================================
    // CONSTRUCTORS
    // =====================================================================

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // ---- STATIC FACTORY METHODS ----
    // These are convenience methods to create responses quickly.

    /**
     * Create a SUCCESS response.
     * Usage: ApiResponse.success("Book added!", book)
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * Create an ERROR response.
     * Usage: ApiResponse.error("Book not found!")
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    // ---- Getters and Setters ----

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
