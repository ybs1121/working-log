package com.toy.workinglog.workinglog.dto;

import java.time.LocalDate;

public record CreateWorkingLogRequest(
        Long projectId,
        Long userId,
        String title,
        String content,
        LocalDate workDate,
        Integer weekOfYear
) {
}
