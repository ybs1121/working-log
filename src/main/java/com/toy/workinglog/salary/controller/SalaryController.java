package com.toy.workinglog.salary.controller;

import com.toy.workinglog.common.dto.ApiResponse;
import com.toy.workinglog.salary.dto.SalaryCreateRequest;
import com.toy.workinglog.salary.dto.SalaryResponse;
import com.toy.workinglog.salary.dto.SalaryUpdateRequest;
import com.toy.workinglog.salary.service.SalaryService;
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
@RequestMapping("/salaries")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    @PostMapping
    public ApiResponse<SalaryResponse> createSalary(@Valid @RequestBody SalaryCreateRequest request) {
        return ApiResponse.success(salaryService.createSalary(request));
    }

    @GetMapping("/{salaryId}")
    public ApiResponse<SalaryResponse> getSalary(@PathVariable Long salaryId) {
        return ApiResponse.success(salaryService.getSalary(salaryId));
    }

    @GetMapping
    public ApiResponse<List<SalaryResponse>> getSalaries() {
        return ApiResponse.success(salaryService.getSalaries());
    }

    @PutMapping("/{salaryId}")
    public ApiResponse<SalaryResponse> updateSalary(@PathVariable Long salaryId, @Valid @RequestBody SalaryUpdateRequest request) {
        return ApiResponse.success(salaryService.updateSalary(salaryId, request));
    }

    @DeleteMapping("/{salaryId}")
    public ApiResponse<Void> deleteSalary(@PathVariable Long salaryId) {
        salaryService.deleteSalary(salaryId);
        return ApiResponse.success(null);
    }
}
