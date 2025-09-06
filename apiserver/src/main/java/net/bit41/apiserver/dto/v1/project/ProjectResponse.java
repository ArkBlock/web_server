package net.bit41.apiserver.dto.v1.project;

import net.bit41.apiserver.entity.ProjectEntity;
import net.bit41.blockdata.modeldto.ProjectConfig;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        ProjectConfig data,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ProjectResponse fromEntity(ProjectEntity entity, ProjectConfig data) {
        return new ProjectResponse(
                entity.getId(),
                data,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
