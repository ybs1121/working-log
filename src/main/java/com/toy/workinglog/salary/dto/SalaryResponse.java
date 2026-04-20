package com.toy.workinglog.salary.dto;

import com.toy.workinglog.salary.entity.Salary;
import com.toy.workinglog.salary.entity.SalaryType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalaryResponse(
        Long salaryId,
        Long orgId,
        Long userId,
        BigDecimal grossAmount,
        BigDecimal tax,
        BigDecimal netAmount,
        LocalDate paymentDate,
        String paymentMonth,
        SalaryType salaryType
) {

    public static SalaryResponse from(Salary salary) {
        return new SalaryResponse(
                salary.getSalaryId(),
                salary.getOrg().getOrgId(),
                salary.getUser().getUserId(),
                salary.getGrossAmount(),
                salary.getTax(),
                salary.getNetAmount(),
                salary.getPaymentDate(),
                salary.getPaymentMonth(),
                salary.getSalaryType()
        );
    }
}
