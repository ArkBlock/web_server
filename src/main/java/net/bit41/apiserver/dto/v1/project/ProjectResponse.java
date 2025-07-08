package net.bit41.apiserver.dto.v1.project;

import net.bit41.apiserver.entity.ProjectEntity;

import java.util.UUID;

public record ProjectResponse(
        UUID id,
        String name,
        String description,
        Object data
) {
    public static ProjectResponse fromEntity(ProjectEntity entity, Object data) {
        return new ProjectResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                data
        );
    }
}
