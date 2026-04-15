package com.toy.workinglog.project.dto;

public record UpdateProjectRequest(
        String name,
        Long authorId,
        String title,
        String content
) {
}
