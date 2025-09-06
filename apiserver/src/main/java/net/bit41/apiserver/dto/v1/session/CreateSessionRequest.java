package net.bit41.apiserver.dto.v1.session;

/*
 * AKA login.
 */
public record CreateSessionRequest(
        String email,
        String password
) {
}
