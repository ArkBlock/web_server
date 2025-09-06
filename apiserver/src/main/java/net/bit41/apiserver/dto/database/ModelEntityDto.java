package net.bit41.apiserver.dto.database;

import net.bit41.blockdata.modeldto.ProjectConfig;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ModelEntityDto(
        UUID id,
        String name,
        String description,
        ProjectConfig data,
        OffsetDateTime createdAt
) {
}
