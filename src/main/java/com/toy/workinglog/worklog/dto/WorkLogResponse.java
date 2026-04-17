package com.toy.workinglog.worklog.dto;

import com.toy.workinglog.worklog.entity.WorkLog;

import java.time.LocalDate;

public record WorkLogResponse(
        Long workLogId,
        Long userId,
        Long projectId,
        LocalDate workDate,
        String title,
        String content
) {

    public static WorkLogResponse from(WorkLog workLog) {
        return new WorkLogResponse(
                workLog.getWorkLogId(),
                workLog.getUserId(),
                workLog.getProjectId(),
                workLog.getWorkDate(),
                workLog.getTitle(),
                workLog.getContent()
        );
    }
}
