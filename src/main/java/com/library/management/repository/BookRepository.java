package com.library.management.repository;

import com.library.management.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * =====================================================================
 * BookRepository - Database operations for the Book entity
 * =====================================================================
 *
 * This repository handles all database operations related to books.
 * We define custom search methods here in addition to the built-in ones.
 *
 * CUSTOM QUERY with @Query:
 * Sometimes the method naming convention isn't enough.
 * We can write our own JPQL (Java Persistence Query Language) queries
 * using the @Query annotation.
 *
 * JPQL is similar to SQL but uses JAVA CLASS NAMES instead of table names:
 * - SQL: SELECT * FROM books WHERE title LIKE '%java%'
 * - JPQL: SELECT b FROM Book b WHERE b.title LIKE '%java%'
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * SEARCH books by keyword.
     * Searches across title, author, AND category fields simultaneously.
     *
     * The @Query annotation lets us write a custom JPQL query.
     *
     * LOWER() converts text to lowercase for case-insensitive search.
     * LIKE '%keyword%' finds any text containing the keyword.
     *
     * Example: searchBooks("java") will find:
     * - Title: "Java Programming" (matches title)
     * - Author: "JavaScript Expert" (matches author)
     * - Category: "Java Development" (matches category)
     *
     * @param keyword the search term
     * @return list of matching books
     */
    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Book> searchBooks(@Param("keyword") String keyword);

    /**
     * Find all books that have at least one copy available.
     * This is for the "Library Services - View Available Books" feature.
     *
     * Spring Data JPA reads this method name and generates:
     * SELECT * FROM books WHERE available_copies > 0
     *
     * @param copies the minimum number of available copies (we pass 0)
     * @return list of available books
     */
    List<Book> findByAvailableCopiesGreaterThan(int copies);
}
