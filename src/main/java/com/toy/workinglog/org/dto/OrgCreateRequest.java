package com.toy.workinglog.org.dto;

import com.toy.workinglog.org.entity.OrgStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record OrgCreateRequest(
        @NotBlank(message = "조직명은 필수입니다.")
        String orgNm,
        @NotNull(message = "가입일은 필수입니다.")
        LocalDate joinedAt,
        LocalDate withdrawnAt,
        @NotNull(message = "조직 상태는 필수입니다.")
        OrgStatus status
) {
}
