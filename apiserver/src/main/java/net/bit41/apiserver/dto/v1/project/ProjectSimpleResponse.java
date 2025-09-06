package net.bit41.apiserver.dto.v1.project;

import net.bit41.apiserver.entity.ProjectEntity;

import java.util.UUID;

public record ProjectSimpleResponse(
        UUID id,
        String name,
        String description
) {
    public static ProjectSimpleResponse fromEntity(ProjectEntity entity) {
        return new ProjectSimpleResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription()
        );
    }
}
