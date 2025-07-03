package net.bit41.apiserver.dto.v1.user;

import net.bit41.apiserver.entity.UserEntity;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PublicUserResponse(
        UUID id,
        String username,
        OffsetDateTime createdAt
) {
    public static PublicUserResponse fromEntity(UserEntity user) {
        return new PublicUserResponse(
                user.getId(),
                user.getUsername(),
                user.getCreatedAt()
        );
    }
}
