package com.toy.workinglog.project.dto;

import com.toy.workinglog.project.entity.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ProjectUpdateRequest(
        @NotBlank(message = "프로젝트 이름은 필수입니다.")
        String name,
        @NotBlank(message = "프로젝트 설명은 필수입니다.")
        String description,
        @NotNull(message = "조직 ID는 필수입니다.")
        Long orgId,
        @NotNull(message = "프로젝트 상태는 필수입니다.")
        ProjectStatus status,
        @NotNull(message = "프로젝트 시작일은 필수입니다.")
        LocalDate startAt,
        @NotNull(message = "프로젝트 종료일은 필수입니다.")
        LocalDate endAt
) {
}
