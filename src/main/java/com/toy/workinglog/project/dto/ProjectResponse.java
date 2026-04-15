package com.toy.workinglog.project.dto;

import com.toy.workinglog.project.entity.Project;

public record ProjectResponse(
        Long id,
        String name,
        Long authorId,
        String title,
        String content
) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getAuthorId(),
                project.getTitle(),
                project.getContent()
        );
    }
}
