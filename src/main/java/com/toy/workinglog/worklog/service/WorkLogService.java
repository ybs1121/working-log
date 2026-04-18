package com.toy.workinglog.worklog.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.entity.ProjectStatus;
import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.user.repository.UserRepository;
import com.toy.workinglog.worklog.dto.WorkLogCreateRequest;
import com.toy.workinglog.worklog.dto.WorkLogResponse;
import com.toy.workinglog.worklog.dto.WorkLogUpdateRequest;
import com.toy.workinglog.worklog.entity.WorkLog;
import com.toy.workinglog.worklog.repository.WorkLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkLogService {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final WorkLogRepository workLogRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    @Transactional
    public WorkLogResponse createWorkLog(WorkLogCreateRequest request) {
        getActiveUser(request.userId());
        getWritableProject(request.projectId());

        WorkLog workLog = workLogRepository.save(
                WorkLog.create(request.userId(), request.projectId(), request.workDate(), request.title(), request.content(), SYSTEM_ACTOR)
        );

        return WorkLogResponse.from(workLog);
    }

    @Transactional(readOnly = true)
    public WorkLogResponse getWorkLog(Long workLogId) {
        return WorkLogResponse.from(getWorkLogEntity(workLogId));
    }

    @Transactional(readOnly = true)
    public List<WorkLogResponse> getWorkLogs() {
        return workLogRepository.findAllByOrderByWorkDateDescWorkLogIdDesc().stream()
                .map(WorkLogResponse::from)
                .toList();
    }

    @Transactional
    public WorkLogResponse updateWorkLog(Long workLogId, WorkLogUpdateRequest request) {
        WorkLog workLog = getWorkLogEntity(workLogId);
        getActiveUser(request.userId());
        getWritableProject(request.projectId());

        workLog.update(request.userId(), request.projectId(), request.workDate(), request.title(), request.content(), SYSTEM_ACTOR);
        return WorkLogResponse.from(workLog);
    }

    @Transactional
    public void deleteWorkLog(Long workLogId) {
        WorkLog workLog = getWorkLogEntity(workLogId);
        // WorkLog 삭제 정책은 hard delete이므로 실제 레코드를 제거한다.
        workLogRepository.delete(workLog);
    }

    private WorkLog getWorkLogEntity(Long workLogId) {
        return workLogRepository.findById(workLogId)
                .orElseThrow(() -> new BizException("WRK00001"));
    }

    private void getActiveUser(Long userId) {
        // 삭제된 사용자는 업무일지 작성 대상에서 제외한다.
        userRepository.findByUserIdAndDelYnFalse(userId)
                .orElseThrow(() -> new BizException("USR00002"));
    }

    private Project getWritableProject(Long projectId) {
        Project project = projectRepository.findByProjectIdAndDelYnFalse(projectId)
                .orElseThrow(() -> new BizException("PRJ00001"));

        // 업무일지는 ACTIVE 상태의 프로젝트에만 작성하거나 수정할 수 있다.
        if (project.getStatus() != ProjectStatus.ACTIVE) {
            throw new BizException("WRK00002");
        }

        return project;
    }
}
