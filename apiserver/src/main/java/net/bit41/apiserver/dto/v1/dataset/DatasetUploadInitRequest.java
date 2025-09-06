package net.bit41.apiserver.dto.v1.dataset;

import jakarta.validation.constraints.Size;

import java.util.List;

public record DatasetUploadInitRequest(
        @Size(min = 1, max = 50)
        String name,

        List<Integer> imageSize
) {
}
