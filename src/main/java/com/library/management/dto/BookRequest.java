package com.library.management.dto;

/**
 * =====================================================================
 * BookRequest DTO - Data sent by the client when ADDING a new book
 * =====================================================================
 *
 * WHAT IS A DTO?
 * DTO = Data Transfer Object
 * It's a simple class used to CARRY DATA between the client (Postman)
 * and our server. Think of it as an "envelope" for data.
 *
 * WHY NOT USE THE ENTITY DIRECTLY?
 * The Book entity has fields like 'id' and 'availableCopies' that the
 * client should NOT set. Using a DTO lets us control exactly what data
 * the client sends.
 *
 * EXAMPLE JSON the client sends:
 * {
 * "title": "Java Programming",
 * "author": "James Gosling",
 * "isbn": "978-0134685991",
 * "category": "Programming",
 * "totalCopies": 5
 * }
 */
public class BookRequest {

    private String title;
    private String author;
    private String isbn;
    private String category;
    private int totalCopies;

    // ---- Getters and Setters ----

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }
}
