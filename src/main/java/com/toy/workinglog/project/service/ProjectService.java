package com.toy.workinglog.project.service;

import com.toy.workinglog.project.dto.CreateProjectRequest;
import com.toy.workinglog.project.dto.ProjectResponse;
import com.toy.workinglog.project.dto.UpdateProjectRequest;
import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public ProjectResponse create(CreateProjectRequest request) {
        validateAuthor(request.authorId());

        Project project = new Project(
                request.name(),
                request.authorId(),
                request.title(),
                request.content(),
                request.status()
        );
        Project savedProject = projectRepository.save(project);
        return ProjectResponse.from(savedProject);
    }

    @Transactional(readOnly = true)
    public ProjectResponse get(Long id) {
        return ProjectResponse.from(findProject(id));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }

    @Transactional
    public ProjectResponse update(Long id, UpdateProjectRequest request) {
        validateAuthor(request.authorId());

        Project project = findProject(id);
        project.update(
                request.name(),
                request.authorId(),
                request.title(),
                request.content(),
                request.status()
        );
        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(Long id) {
        Project project = findProject(id);
        projectRepository.delete(project);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private void validateAuthor(Long authorId) {
        if (!userRepository.existsById(authorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found");
        }
    }
}
