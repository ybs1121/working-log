package com.toy.workinglog.org.controller;

import com.toy.workinglog.common.dto.ApiResponse;
import com.toy.workinglog.org.dto.OrgCreateRequest;
import com.toy.workinglog.org.dto.OrgResponse;
import com.toy.workinglog.org.dto.OrgUpdateRequest;
import com.toy.workinglog.org.service.OrgService;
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
@RequestMapping("/orgs")
@RequiredArgsConstructor
public class OrgController {

    private final OrgService orgService;

    @PostMapping
    public ApiResponse<OrgResponse> createOrg(@Valid @RequestBody OrgCreateRequest request) {
        return ApiResponse.success(orgService.createOrg(request));
    }

    @GetMapping("/{orgId}")
    public ApiResponse<OrgResponse> getOrg(@PathVariable Long orgId) {
        return ApiResponse.success(orgService.getOrg(orgId));
    }

    @GetMapping
    public ApiResponse<List<OrgResponse>> getOrgs() {
        return ApiResponse.success(orgService.getOrgs());
    }

    @PutMapping("/{orgId}")
    public ApiResponse<OrgResponse> updateOrg(@PathVariable Long orgId, @Valid @RequestBody OrgUpdateRequest request) {
        return ApiResponse.success(orgService.updateOrg(orgId, request));
    }

    @DeleteMapping("/{orgId}")
    public ApiResponse<Void> deleteOrg(@PathVariable Long orgId) {
        orgService.deleteOrg(orgId);
        return ApiResponse.success(null);
    }
}
