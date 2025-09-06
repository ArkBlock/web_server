package net.bit41.apiserver.dto.v1.dataset;

import jakarta.validation.constraints.*;
import software.amazon.awssdk.services.s3.model.CompletedPart;

import java.util.List;
import java.util.UUID;

public record DatasetUploadCompleteRequest(
        @NotNull
        UUID id,

        @NotEmpty
        List<Part> parts
) {
    public record Part(
            @NotNull
            @Min(0)
            @Max(10_000)
            Integer partNumber,

            @NotBlank
            String eTag
    ) {
        public CompletedPart toAwsPart() {
            return CompletedPart.builder()
                    .partNumber(partNumber)
                    .eTag(eTag)
                    .build();
        }
    }
}
