package com.toy.workinglog.workinglog.service;

import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.user.repository.UserRepository;
import com.toy.workinglog.workinglog.dto.CreateWorkingLogRequest;
import com.toy.workinglog.workinglog.dto.UpdateWorkingLogRequest;
import com.toy.workinglog.workinglog.dto.WorkingLogResponse;
import com.toy.workinglog.workinglog.entity.WorkingLog;
import com.toy.workinglog.workinglog.repository.WorkingLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkingLogService {

    private final WorkingLogRepository workingLogRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public WorkingLogResponse create(CreateWorkingLogRequest request) {
        validateReferences(request.projectId(), request.userId());

        WorkingLog workingLog = new WorkingLog(
                request.projectId(),
                request.userId(),
                request.title(),
                request.content(),
                request.workDate(),
                request.weekOfYear()
        );
        WorkingLog savedWorkingLog = workingLogRepository.save(workingLog);
        return WorkingLogResponse.from(savedWorkingLog);
    }

    @Transactional(readOnly = true)
    public WorkingLogResponse get(Long id) {
        return WorkingLogResponse.from(findWorkingLog(id));
    }

    @Transactional(readOnly = true)
    public List<WorkingLogResponse> getAll() {
        return workingLogRepository.findAll()
                .stream()
                .map(WorkingLogResponse::from)
                .toList();
    }

    @Transactional
    public WorkingLogResponse update(Long id, UpdateWorkingLogRequest request) {
        validateReferences(request.projectId(), request.userId());

        WorkingLog workingLog = findWorkingLog(id);
        workingLog.update(
                request.projectId(),
                request.userId(),
                request.title(),
                request.content(),
                request.workDate(),
                request.weekOfYear()
        );
        return WorkingLogResponse.from(workingLog);
    }

    @Transactional
    public void delete(Long id) {
        WorkingLog workingLog = findWorkingLog(id);
        workingLogRepository.delete(workingLog);
    }

    private WorkingLog findWorkingLog(Long id) {
        return workingLogRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Working log not found"));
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
