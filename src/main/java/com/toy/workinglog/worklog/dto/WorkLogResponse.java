package com.toy.workinglog.worklog.dto;

import com.toy.workinglog.worklog.entity.WorkLog;

import java.time.LocalDate;

public record WorkLogResponse(
        Long id,
        Long projectId,
        Long userId,
        String title,
        String content,
        LocalDate workDate,
        Integer weekOfYear
) {
    public static WorkLogResponse from(WorkLog workLog) {
        return new WorkLogResponse(
                workLog.getId(),
                workLog.getProjectId(),
                workLog.getUserId(),
                workLog.getTitle(),
                workLog.getContent(),
                workLog.getWorkDate(),
                workLog.getWeekOfYear()
        );
    }
}
