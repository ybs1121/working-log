package com.toy.workinglog.worklog.controller;

import com.toy.workinglog.common.dto.ApiResponse;
import com.toy.workinglog.worklog.dto.WorkLogCreateRequest;
import com.toy.workinglog.worklog.dto.WorkLogResponse;
import com.toy.workinglog.worklog.dto.WorkLogUpdateRequest;
import com.toy.workinglog.worklog.service.WorkLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/worklogs")
@RequiredArgsConstructor
public class WorkLogController {

    private final WorkLogService workLogService;

    @PostMapping
    public ApiResponse<WorkLogResponse> createWorkLog(@Valid @RequestBody WorkLogCreateRequest request) {
        return ApiResponse.success(workLogService.createWorkLog(request));
    }

    @GetMapping("/{workLogId}")
    public ApiResponse<WorkLogResponse> getWorkLog(@PathVariable Long workLogId) {
        return ApiResponse.success(workLogService.getWorkLog(workLogId));
    }

    @GetMapping
    public ApiResponse<List<WorkLogResponse>> getWorkLogs() {
        return ApiResponse.success(workLogService.getWorkLogs());
    }

    @PutMapping("/{workLogId}")
    public ApiResponse<WorkLogResponse> updateWorkLog(@PathVariable Long workLogId, @Valid @RequestBody WorkLogUpdateRequest request) {
        return ApiResponse.success(workLogService.updateWorkLog(workLogId, request));
    }

    @DeleteMapping("/{workLogId}")
    public ApiResponse<Void> deleteWorkLog(@PathVariable Long workLogId) {
        workLogService.deleteWorkLog(workLogId);
        return ApiResponse.success(null);
    }

}
