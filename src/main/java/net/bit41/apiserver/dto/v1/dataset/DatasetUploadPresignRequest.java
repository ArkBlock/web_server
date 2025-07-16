package net.bit41.apiserver.dto.v1.dataset;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DatasetUploadPresignRequest(
        @NotNull
        UUID id,

        @NotNull
        @Min(0)
        @Max(10_000)
        Integer partNumber
) {
}
