package net.bit41.apiserver.dto.v1.project;

public record CreateProjectRequest(
        String name,
        String description,
        Object data
) {}
