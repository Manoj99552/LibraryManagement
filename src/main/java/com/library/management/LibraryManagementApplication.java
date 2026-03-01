package com.library.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =====================================================================
 * LibraryManagementApplication - THE STARTING POINT OF OUR APPLICATION
 * =====================================================================
 *
 * This is the MAIN CLASS of our Spring Boot application.
 * Think of it as the "ignition key" of a car - everything starts here.
 *
 * @SpringBootApplication is a powerful annotation that combines 3 things:
 *                        1. @Configuration - This class can define beans
 *                        (objects managed by Spring)
 *                        2. @EnableAutoConfiguration - Spring Boot
 *                        automatically configures things for us
 *                        3. @ComponentScan - Spring scans all packages below
 *                        this one to find
 *                        Controllers, Services, Repositories, etc.
 *
 *                        HOW IT WORKS:
 *                        1. You run this class (click the green play button in
 *                        IntelliJ)
 *                        2. SpringApplication.run() starts the Spring Boot
 *                        framework
 *                        3. Spring Boot:
 *                        a. Scans all packages for components
 *                        (@Controller, @Service, @Repository)
 *                        b. Sets up the database connection
 *                        c. Starts the embedded Tomcat server on port 8080
 *                        d. Your REST APIs are now ready to receive requests!
 */
@SpringBootApplication
public class LibraryManagementApplication {

    public static void main(String[] args) {
        // This single line does ALL the heavy lifting:
        // - Creates the Spring application context
        // - Starts embedded Tomcat server
        // - Initializes all beans and components
        SpringApplication.run(LibraryManagementApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Library Management System is RUNNING  ");
        System.out.println("  URL: http://localhost:8080             ");
        System.out.println("========================================");
    }
}
