package net.bit41.apiserver.dto.v1.project;

import jakarta.validation.constraints.Size;

public record UpdateProjectRequest(
        @Size(min = 1, max = 50)
        String name,

        @Size(max = 500)
        String description,

        Object data
) {
}
