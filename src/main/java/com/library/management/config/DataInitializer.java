package com.library.management.config;

import com.library.management.model.Book;
import com.library.management.model.Role;
import com.library.management.model.User;
import com.library.management.repository.BookRepository;
import com.library.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * =====================================================================
 * DataInitializer - Seeds the database with sample data on startup
 * =====================================================================
 *
 * WHAT IS CommandLineRunner?
 * CommandLineRunner is a Spring Boot interface with a run() method.
 * Any class that implements it will have its run() method called
 * AUTOMATICALLY when the application starts.
 *
 * Think of it as: "Do this ONCE when the library opens for the first time."
 *
 * WHAT THIS CLASS DOES:
 * When the application starts, it:
 * 1. Creates a LIBRARIAN user (admin)
 * 2. Creates a MEMBER user (for testing)
 * 3. Adds 5 sample books to the library
 *
 * WHY DO WE NEED THIS?
 * Without sample data, the database is EMPTY when you start the app.
 * You'd have to manually insert data every time, which is tedious.
 * This makes testing easy - just start the app and go!
 *
 * IMPORTANT:
 * We check if users already exist before creating them.
 * This prevents "duplicate entry" errors when you restart the app.
 */
@Component // Spring will automatically create this bean and call run()
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * This method runs ONCE when the application starts.
     * It seeds the database with sample users and books.
     */
    @Override
    public void run(String... args) throws Exception {

        // ============================================================
        // SEED USERS (only if they don't already exist)
        // ============================================================

        // Create a LIBRARIAN user (admin)
        if (!userRepository.existsByUsername("admin")) {
            User librarian = new User(
                    "admin", // username
                    passwordEncoder.encode("admin123"), // password (encrypted!)
                    "Admin Librarian", // full name
                    "admin@library.com", // email
                    Role.ROLE_LIBRARIAN // role
            );
            userRepository.save(librarian);
            System.out.println("✅ Created LIBRARIAN user: admin / admin123");
        }

        // Create a MEMBER user (for testing)
        if (!userRepository.existsByUsername("john")) {
            User member = new User(
                    "john", // username
                    passwordEncoder.encode("john123"), // password (encrypted!)
                    "John Doe", // full name
                    "john@example.com", // email
                    Role.ROLE_MEMBER // role
            );
            userRepository.save(member);
            System.out.println("✅ Created MEMBER user: john / john123");
        }

        // ============================================================
        // SEED BOOKS (only if the database is empty)
        // ============================================================

        if (bookRepository.count() == 0) {
            bookRepository.save(new Book(
                    "Java Programming", // title
                    "James Gosling", // author
                    "978-0134685991", // isbn
                    "Programming", // category
                    5 // total copies
            ));

            bookRepository.save(new Book(
                    "Spring Boot in Action",
                    "Craig Walls",
                    "978-1617292545",
                    "Framework",
                    3));

            bookRepository.save(new Book(
                    "Data Structures and Algorithms",
                    "Robert Lafore",
                    "978-0672324536",
                    "Computer Science",
                    4));

            bookRepository.save(new Book(
                    "Clean Code",
                    "Robert C. Martin",
                    "978-0132350884",
                    "Software Engineering",
                    6));

            bookRepository.save(new Book(
                    "Head First Design Patterns",
                    "Eric Freeman",
                    "978-0596007126",
                    "Design Patterns",
                    2));

            System.out.println("✅ Added 5 sample books to the library!");
        }

        System.out.println("");
        System.out.println("====================================================");
        System.out.println("  📚 Sample Data Ready! Use these accounts to test: ");
        System.out.println("  🔑 Librarian -> username: admin, password: admin123");
        System.out.println("  🔑 Member    -> username: john,  password: john123 ");
        System.out.println("====================================================");
    }
}
