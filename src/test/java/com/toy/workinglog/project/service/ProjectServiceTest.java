package com.toy.workinglog.project.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.project.dto.ProjectCreateRequest;
import com.toy.workinglog.project.dto.ProjectResponse;
import com.toy.workinglog.project.dto.ProjectUpdateRequest;
import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.entity.ProjectStatus;
import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.user.entity.User;
import com.toy.workinglog.user.repository.UserRepository;
import com.toy.workinglog.worklog.entity.WorkLog;
import com.toy.workinglog.worklog.repository.WorkLogRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ProjectServiceTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private WorkLogRepository workLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("프로젝트를 생성할 수 있다")
    void createProject() {
        ProjectCreateRequest request = new ProjectCreateRequest(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        );

        ProjectResponse response = projectService.createProject(request);

        assertThat(response.projectId()).isNotNull();
        assertThat(response.name()).isEqualTo("프로젝트 A");
        assertThat(response.status()).isEqualTo(ProjectStatus.WAITING);
    }

    @Test
    @DisplayName("생성된 프로젝트는 기본 상태가 WAITING이다")
    void createProjectWithDefaultStatusWaiting() {
        ProjectCreateRequest request = new ProjectCreateRequest(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        );

        ProjectResponse response = projectService.createProject(request);
        Project savedProject = projectRepository.findById(response.projectId()).orElseThrow();

        assertThat(savedProject.getStatus()).isEqualTo(ProjectStatus.WAITING);
        assertThat(savedProject.isDelYn()).isFalse();
    }

    @Test
    @DisplayName("삭제되지 않은 프로젝트를 단건 조회할 수 있다")
    void getProject() {
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));

        ProjectResponse response = projectService.getProject(savedProject.getProjectId());

        assertThat(response.projectId()).isEqualTo(savedProject.getProjectId());
        assertThat(response.name()).isEqualTo("프로젝트 A");
    }

    @Test
    @DisplayName("삭제된 프로젝트는 단건 조회할 수 없다")
    void getProjectFailsWhenDeleted() {
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        savedProject.delete();

        assertThatThrownBy(() -> projectService.getProject(savedProject.getProjectId()))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00001");
    }

    @Test
    @DisplayName("삭제되지 않은 프로젝트만 목록 조회된다")
    void getProjects() {
        Project activeProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        Project deletedProject = projectRepository.save(Project.create(
                "프로젝트 B",
                "설명",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31)
        ));
        deletedProject.delete();

        assertThat(projectService.getProjects())
                .extracting(ProjectResponse::projectId)
                .containsExactly(activeProject.getProjectId());
    }

    @Test
    @DisplayName("프로젝트 정보를 수정할 수 있다")
    void updateProject() {
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        ProjectUpdateRequest request = new ProjectUpdateRequest(
                "프로젝트 B",
                "변경 설명",
                ProjectStatus.ACTIVE,
                LocalDate.of(2026, 4, 5),
                LocalDate.of(2026, 5, 5)
        );

        ProjectResponse response = projectService.updateProject(savedProject.getProjectId(), request);

        assertThat(response.name()).isEqualTo("프로젝트 B");
        assertThat(response.description()).isEqualTo("변경 설명");
        assertThat(response.status()).isEqualTo(ProjectStatus.ACTIVE);
    }

    @Test
    @DisplayName("존재하지 않는 프로젝트는 수정할 수 없다")
    void updateProjectFailsWhenNotFound() {
        ProjectUpdateRequest request = new ProjectUpdateRequest(
                "프로젝트 B",
                "변경 설명",
                ProjectStatus.ACTIVE,
                LocalDate.of(2026, 4, 5),
                LocalDate.of(2026, 5, 5)
        );

        assertThatThrownBy(() -> projectService.updateProject(999L, request))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00001");
    }

    @Test
    @DisplayName("프로젝트를 소프트 삭제할 수 있다")
    void deleteProject() {
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));

        projectService.deleteProject(savedProject.getProjectId());

        Project deletedProject = projectRepository.findById(savedProject.getProjectId()).orElseThrow();
        assertThat(deletedProject.isDelYn()).isTrue();
    }

    @Test
    @DisplayName("최근 2주 업무일지가 있는 프로젝트는 삭제할 수 없다")
    void deleteProjectFailsWhenRecentWorkLogExists() {
        User user = userRepository.save(User.create("홍길동", "project-delete-check@example.com"));
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        workLogRepository.save(WorkLog.create(
                user.getUserId(),
                savedProject.getProjectId(),
                LocalDate.now().minusDays(7),
                "업무일지 제목",
                "업무일지 내용"
        ));

        assertThatThrownBy(() -> projectService.deleteProject(savedProject.getProjectId()))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00002");
    }

    @Test
    @DisplayName("이미 삭제된 프로젝트는 삭제할 수 없다")
    void deleteProjectFailsWhenAlreadyDeleted() {
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        savedProject.delete();

        assertThatThrownBy(() -> projectService.deleteProject(savedProject.getProjectId()))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00001");
    }
}
