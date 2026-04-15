package com.toy.workinglog.workinglog.dto;

import com.toy.workinglog.workinglog.entity.WorkingLog;

import java.time.LocalDate;

public record WorkingLogResponse(
        Long id,
        Long projectId,
        Long userId,
        String title,
        String content,
        LocalDate workDate,
        Integer weekOfYear
) {
    public static WorkingLogResponse from(WorkingLog workingLog) {
        return new WorkingLogResponse(
                workingLog.getId(),
                workingLog.getProjectId(),
                workingLog.getUserId(),
                workingLog.getTitle(),
                workingLog.getContent(),
                workingLog.getWorkDate(),
                workingLog.getWeekOfYear()
        );
    }
}
