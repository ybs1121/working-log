package com.toy.workinglog.worklog.dto;

import java.time.LocalDate;

public record UpdateWorkLogRequest(
        Long projectId,
        Long userId,
        String title,
        String content,
        LocalDate workDate,
        Integer weekOfYear
) {
}
