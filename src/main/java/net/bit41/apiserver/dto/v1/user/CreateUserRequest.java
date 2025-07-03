package net.bit41.apiserver.dto.v1.user;

/*
 * AKA register.
 */
public record CreateUserRequest(
        String email,
        String password,
        String username
) {}
