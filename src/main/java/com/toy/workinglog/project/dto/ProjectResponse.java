package com.toy.workinglog.project.dto;

import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.entity.ProjectStatus;

public record ProjectResponse(
        Long id,
        String name,
        Long authorId,
        String title,
        String content,
        ProjectStatus status
) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getAuthorId(),
                project.getTitle(),
                project.getContent(),
                project.getStatus()
        );
    }
}
