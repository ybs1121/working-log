package com.toy.workinglog.project.dto;

import com.toy.workinglog.project.entity.ProjectStatus;

public record UpdateProjectRequest(
        String name,
        Long authorId,
        String title,
        String content,
        ProjectStatus status
) {
}
