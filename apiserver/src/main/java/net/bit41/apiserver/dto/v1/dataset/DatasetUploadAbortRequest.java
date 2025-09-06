package net.bit41.apiserver.dto.v1.dataset;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DatasetUploadAbortRequest(
        @NotNull
        UUID id
) {
}
