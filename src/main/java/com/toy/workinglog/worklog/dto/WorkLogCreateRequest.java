package com.toy.workinglog.worklog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record WorkLogCreateRequest(
        @NotNull(message = "사용자 ID는 필수입니다.")
        Long userId,
        @NotNull(message = "프로젝트 ID는 필수입니다.")
        Long projectId,
        @NotNull(message = "작업일은 필수입니다.")
        LocalDate workDate,
        @NotBlank(message = "업무일지 제목은 필수입니다.")
        String title,
        @NotBlank(message = "업무일지 내용은 필수입니다.")
        String content
) {
}
