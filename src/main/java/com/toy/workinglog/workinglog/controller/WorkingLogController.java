package com.toy.workinglog.workinglog.controller;

import com.toy.workinglog.workinglog.dto.CreateWorkingLogRequest;
import com.toy.workinglog.workinglog.dto.UpdateWorkingLogRequest;
import com.toy.workinglog.workinglog.dto.WorkingLogResponse;
import com.toy.workinglog.workinglog.service.WorkingLogService;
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
@RequestMapping("/api/workinglogs")
public class WorkingLogController {

    private final WorkingLogService workingLogService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkingLogResponse create(@RequestBody CreateWorkingLogRequest request) {
        return workingLogService.create(request);
    }

    @GetMapping("/{id}")
    public WorkingLogResponse get(@PathVariable Long id) {
        return workingLogService.get(id);
    }

    @GetMapping
    public List<WorkingLogResponse> getAll() {
        return workingLogService.getAll();
    }

    @PutMapping("/{id}")
    public WorkingLogResponse update(@PathVariable Long id, @RequestBody UpdateWorkingLogRequest request) {
        return workingLogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        workingLogService.delete(id);
    }
}
