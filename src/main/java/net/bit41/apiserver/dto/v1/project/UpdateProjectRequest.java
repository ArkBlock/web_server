package net.bit41.apiserver.dto.v1.project;

public record UpdateProjectRequest(
        String name,
        String description,
        Object data
) {}
