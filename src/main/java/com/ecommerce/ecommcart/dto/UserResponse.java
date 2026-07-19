package com.ecommerce.ecommcart.dto;

import com.ecommerce.ecommcart.model.User;

import java.time.Instant;

/**
 * View of a user returned to API clients.
 */
public record UserResponse(
        Long id,
        String name,
        String email,
        Instant createdAt,
        Instant updatedAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
