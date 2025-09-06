package net.bit41.apiserver.dto.v1.dataset;

import net.bit41.apiserver.entity.DatasetEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record DatasetResponse(
        UUID id,
        String name,
        boolean isUploaded,
        List<Integer> imageSize,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static DatasetResponse fromEntity(DatasetEntity entity) {
        return new DatasetResponse(
                entity.getId(),
                entity.getName(),
                entity.isUploaded(),
                entity.getImageSize(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
