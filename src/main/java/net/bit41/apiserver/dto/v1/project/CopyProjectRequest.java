package net.bit41.apiserver.dto.v1.project;

import java.util.UUID;

public record CopyProjectRequest(
        UUID id,
        String name
) {
}
