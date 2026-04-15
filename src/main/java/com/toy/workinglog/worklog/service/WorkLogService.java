package com.toy.workinglog.worklog.service;

import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.user.repository.UserRepository;
import com.toy.workinglog.worklog.dto.CreateWorkLogRequest;
import com.toy.workinglog.worklog.dto.UpdateWorkLogRequest;
import com.toy.workinglog.worklog.dto.WorkLogResponse;
import com.toy.workinglog.worklog.entity.WorkLog;
import com.toy.workinglog.worklog.repository.WorkLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkLogService {

    private final WorkLogRepository workLogRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public WorkLogResponse create(CreateWorkLogRequest request) {
        validateReferences(request.projectId(), request.userId());

        WorkLog workLog = new WorkLog(
                request.projectId(),
                request.userId(),
                request.title(),
                request.content(),
                request.workDate(),
                request.weekOfYear()
        );
        WorkLog savedWorkLog = workLogRepository.save(workLog);
        return WorkLogResponse.from(savedWorkLog);
    }

    @Transactional(readOnly = true)
    public WorkLogResponse get(Long id) {
        return WorkLogResponse.from(findWorkLog(id));
    }

    @Transactional(readOnly = true)
    public List<WorkLogResponse> getAll() {
        return workLogRepository.findAll()
                .stream()
                .map(WorkLogResponse::from)
                .toList();
    }

    @Transactional
    public WorkLogResponse update(Long id, UpdateWorkLogRequest request) {
        validateReferences(request.projectId(), request.userId());

        WorkLog workLog = findWorkLog(id);
        workLog.update(
                request.projectId(),
                request.userId(),
                request.title(),
                request.content(),
                request.workDate(),
                request.weekOfYear()
        );
        return WorkLogResponse.from(workLog);
    }

    @Transactional
    public void delete(Long id) {
        WorkLog workLog = findWorkLog(id);
        workLogRepository.delete(workLog);
    }

    private WorkLog findWorkLog(Long id) {
        return workLogRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Work log not found"));
    }

    private void validateReferences(Long projectId, Long userId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }
}
