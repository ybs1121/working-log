package com.toy.workinglog.project.dto;

public record CreateProjectRequest(
        String name,
        Long authorId,
        String title,
        String content
) {
}
