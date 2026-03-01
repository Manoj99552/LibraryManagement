package com.library.management.service;

import com.library.management.dto.BookRequest;
import com.library.management.model.Book;
import com.library.management.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * =====================================================================
 * BookService - Business logic for book operations
 * =====================================================================
 *
 * This service handles:
 * 1. Adding new books to the library (Librarian only)
 * 2. Getting all books (Library Services)
 * 3. Getting available books only (Library Services)
 * 4. Searching books by keyword (Enquiry feature)
 * 5. Finding a specific book by ID
 *
 * REAL-LIFE ANALOGY:
 * Think of this as the "Catalog Department" of a library.
 * They manage what books exist, how many copies there are,
 * and help people find books.
 */
@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    /**
     * ADD a new book to the library.
     * Only the LIBRARIAN should be able to do this (enforced in SecurityConfig).
     *
     * Takes the data from BookRequest DTO and creates a Book entity.
     * Available copies = total copies (all new books start on the shelf).
     *
     * @param request the book data from the client
     * @return the saved Book entity
     */
    public Book addBook(BookRequest request) {
        Book book = new Book(
                request.getTitle(),
                request.getAuthor(),
                request.getIsbn(),
                request.getCategory(),
                request.getTotalCopies());
        return bookRepository.save(book);
    }

    /**
     * GET ALL books in the library.
     * Returns every book regardless of availability.
     *
     * This is the "Library Services - View All Books" feature.
     */
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * GET only AVAILABLE books (books that have at least 1 copy on the shelf).
     *
     * This is the "Library Services - View Available Books" feature.
     * Members use this to see what they can borrow right now.
     */
    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }

    /**
     * SEARCH books by keyword.
     * Searches across title, author, AND category simultaneously.
     *
     * This is the "Enquiry" feature.
     *
     * Example: searchBooks("java") finds:
     * - "Java Programming" (title match)
     * - "Spring Boot Guide" by "Java Expert" (author match)
     * - "Introduction to Coding" in category "Java" (category match)
     *
     * @param keyword the search term
     * @return list of matching books
     */
    public List<Book> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword);
    }

    /**
     * FIND a specific book by its ID.
     * Throws an exception if the book doesn't exist.
     *
     * Used by TransactionService when checking out/returning/reserving a book.
     * We need to find the book first before we can perform any operation on it.
     *
     * @param id the book ID
     * @return the Book entity
     * @throws RuntimeException if book not found
     */
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));
    }
}
