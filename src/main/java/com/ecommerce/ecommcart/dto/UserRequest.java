package com.ecommerce.ecommcart.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for creating or updating a user.
 */
public record UserRequest(

        @NotBlank(message = "name is required")
        @Size(max = 255)
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid address")
        @Size(max = 255)
        String email
) {
}
