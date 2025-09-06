package net.bit41.apiserver.dto.v1.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/*
 * AKA register.
 */
public record CreateUserRequest(
        @Email
        String email,

        @Size(min = 8, max = 100)
        String password,

        @Size(min = 2, max = 30)
        String username
) {
}
