package net.bit41.apiserver.dto.v1.model;

import net.bit41.apiserver.entity.ModelEntity;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ModelSimpleResponse(
        UUID id,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ModelSimpleResponse fromEntity(ModelEntity entity) {
        return new ModelSimpleResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
