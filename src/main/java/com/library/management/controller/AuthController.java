package com.library.management.controller;

import com.library.management.dto.ApiResponse;
import com.library.management.dto.RegisterRequest;
import com.library.management.model.User;
import com.library.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * =====================================================================
 * AuthController - REST API for user registration
 * =====================================================================
 *
 * THIS CONTROLLER HANDLES:
 * POST /api/auth/register → Register a new member account
 *
 * This endpoint is OPEN (no authentication required).
 * Anyone can create a new account by sending their details.
 *
 * WHY IS IT OPEN?
 * Chicken-and-egg problem: You can't log in to register because
 * you don't have an account yet! So registration must be public.
 *
 * NOTE: New registrations are always MEMBER role.
 * LIBRARIAN accounts are created through DataInitializer or directly in the
 * database.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * REGISTER A NEW USER
     * ====================
     * HTTP Method: POST
     * URL: http://localhost:8080/api/auth/register
     * Auth: NONE (public endpoint)
     *
     * REQUEST BODY:
     * {
     * "username": "alice",
     * "password": "alice123",
     * "fullName": "Alice Smith",
     * "email": "alice@example.com"
     * }
     *
     * SUCCESS RESPONSE (201 Created):
     * {
     * "success": true,
     * "message": "User registered successfully! You can now login with Basic
     * Auth.",
     * "data": {
     * "id": 3,
     * "username": "alice",
     * "fullName": "Alice Smith",
     * "email": "alice@example.com",
     * "role": "ROLE_MEMBER"
     * }
     * }
     *
     * ERROR RESPONSE (400 Bad Request):
     * {
     * "success": false,
     * "message": "Username 'alice' is already taken!",
     * "data": null
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.registerUser(request);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(
                            "User registered successfully! You can now login with Basic Auth.",
                            user));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}
