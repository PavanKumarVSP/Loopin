package com.loopin.identity_service.dto.response;

/**
 * Response DTO returned after successful user registration.
 *
 * Exposes safe user information without revealing sensitive
 * details such as the password or password hash.
 */
public record RegistrationResponse(
        Long userId,
        String username,
        String email,
        String displayName,
        String role,
        String accountStatus
) {
}
