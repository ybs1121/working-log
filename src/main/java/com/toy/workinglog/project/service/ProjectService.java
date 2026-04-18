package com.toy.workinglog.project.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.service.OrgService;
import com.toy.workinglog.project.dto.ProjectCreateRequest;
import com.toy.workinglog.project.dto.ProjectResponse;
import com.toy.workinglog.project.dto.ProjectUpdateRequest;
import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.worklog.repository.WorkLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final ProjectRepository projectRepository;
    private final WorkLogRepository workLogRepository;
    private final OrgService orgService;

    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        Org org = orgService.getActiveOrg(request.orgId());
        Project project = projectRepository.save(
                Project.create(request.name(), request.description(), request.startAt(), request.endAt(), org, SYSTEM_ACTOR)
        );
        return ProjectResponse.from(project);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long projectId) {
        return ProjectResponse.from(getActiveProject(projectId));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects() {
        return projectRepository.findAllByDelYnFalse().stream()
                .map(ProjectResponse::from)
                .toList();
    }

    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectUpdateRequest request) {
        Project project = getActiveProject(projectId);
        Org org = orgService.getActiveOrg(request.orgId());
        project.update(
                request.name(),
                request.description(),
                request.status(),
                request.startAt(),
                request.endAt(),
                org,
                SYSTEM_ACTOR
        );
        return ProjectResponse.from(project);
    }

    @Transactional
    public void deleteProject(Long projectId) {
        Project project = getActiveProject(projectId);

        // 최근 2주 WorkLog가 있는 프로젝트는 삭제할 수 없다.
        if (workLogRepository.existsByProjectIdAndWorkDateGreaterThanEqual(project.getProjectId(), LocalDate.now().minusWeeks(2))) {
            throw new BizException("PRJ00002");
        }

        project.delete(SYSTEM_ACTOR);
    }

    private Project getActiveProject(Long projectId) {
        // 삭제된 프로젝트는 조회/수정/삭제 대상에서 제외한다.
        return projectRepository.findByProjectIdAndDelYnFalse(projectId)
                .orElseThrow(() -> new BizException("PRJ00001"));
    }
}
