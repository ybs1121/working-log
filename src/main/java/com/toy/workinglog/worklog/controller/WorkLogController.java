package com.toy.workinglog.worklog.controller;

import com.toy.workinglog.worklog.dto.CreateWorkLogRequest;
import com.toy.workinglog.worklog.dto.UpdateWorkLogRequest;
import com.toy.workinglog.worklog.dto.WorkLogResponse;
import com.toy.workinglog.worklog.service.WorkLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/worklogs")
public class WorkLogController {

    private final WorkLogService workLogService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkLogResponse create(@RequestBody CreateWorkLogRequest request) {
        return workLogService.create(request);
    }

    @GetMapping("/{id}")
    public WorkLogResponse get(@PathVariable Long id) {
        return workLogService.get(id);
    }

    @GetMapping
    public List<WorkLogResponse> getAll() {
        return workLogService.getAll();
    }

    @PutMapping("/{id}")
    public WorkLogResponse update(@PathVariable Long id, @RequestBody UpdateWorkLogRequest request) {
        return workLogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        workLogService.delete(id);
    }
}
