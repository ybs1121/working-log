package com.toy.workinglog.project.dto;

import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.entity.ProjectStatus;

import java.time.LocalDate;

public record ProjectResponse(
        Long projectId,
        String name,
        String description,
        ProjectStatus status,
        LocalDate startAt,
        LocalDate endAt
) {

    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getProjectId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getStartAt(),
                project.getEndAt()
        );
    }
}
