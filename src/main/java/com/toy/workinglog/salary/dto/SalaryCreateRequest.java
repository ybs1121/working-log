package com.toy.workinglog.salary.dto;

import com.toy.workinglog.salary.entity.SalaryType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryCreateRequest(
        @NotNull(message = "조직 ID는 필수입니다.")
        Long orgId,
        @NotNull(message = "사용자 ID는 필수입니다.")
        Long userId,
        @NotNull(message = "지급액은 필수입니다.")
        @DecimalMin(value = "0.00", inclusive = false, message = "지급액은 0보다 커야 합니다.")
        BigDecimal grossAmount,
        @NotNull(message = "세금은 필수입니다.")
        @DecimalMin(value = "0.00", message = "세금은 0 이상이어야 합니다.")
        BigDecimal tax,
        @NotNull(message = "지급일자는 필수입니다.")
        LocalDate paymentDate,
        @NotNull(message = "지급월은 필수입니다.")
        @Pattern(regexp = "^\\d{6}$", message = "지급월은 yyyyMM 형식이어야 합니다.")
        String paymentMonth,
        @NotNull(message = "급여 구분은 필수입니다.")
        SalaryType salaryType
) {
}
