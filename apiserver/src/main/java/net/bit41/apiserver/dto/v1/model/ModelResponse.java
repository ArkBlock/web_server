package net.bit41.apiserver.dto.v1.model;

import net.bit41.apiserver.entity.ModelEntity;
import net.bit41.blockdata.modeldto.ProjectConfig;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ModelResponse(
        UUID id,
        ProjectConfig data,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ModelResponse fromEntity(ModelEntity entity, ProjectConfig data) {
        return new ModelResponse(
                entity.getId(),
                data,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
