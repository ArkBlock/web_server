package net.bit41.apiserver.dto.v1.dataset;

import net.bit41.apiserver.entity.DatasetEntity;

import java.time.OffsetDateTime;

public record DatasetResponse(
        String name,
        boolean isUploaded,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static DatasetResponse fromEntity(DatasetEntity entity) {
        return new DatasetResponse(
                entity.getName(),
                entity.isUploaded(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
