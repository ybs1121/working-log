package com.toy.workinglog.project.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.entity.OrgStatus;
import com.toy.workinglog.org.repository.OrgRepository;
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

    private static final String SYSTEM_ACTOR = "SYSTEM";

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private WorkLogRepository workLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrgRepository orgRepository;

    @Test
    @DisplayName("프로젝트를 생성할 수 있다")
    void createProject() {
        Org org = createOrg("프로젝트 조직");
        ProjectCreateRequest request = new ProjectCreateRequest(
                "프로젝트 A",
                "설명",
                org.getOrgId(),
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        );

        ProjectResponse response = projectService.createProject(request);

        assertThat(response.projectId()).isNotNull();
        assertThat(response.name()).isEqualTo("프로젝트 A");
        assertThat(response.orgId()).isEqualTo(org.getOrgId());
        assertThat(response.status()).isEqualTo(ProjectStatus.WAITING);
    }

    @Test
    @DisplayName("생성된 프로젝트는 기본 상태가 WAITING이다")
    void createProjectWithDefaultStatusWaiting() {
        Org org = createOrg("기본 조직");
        ProjectCreateRequest request = new ProjectCreateRequest(
                "프로젝트 A",
                "설명",
                org.getOrgId(),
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
        Org org = createOrg("조회 조직");
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));

        ProjectResponse response = projectService.getProject(savedProject.getProjectId());

        assertThat(response.projectId()).isEqualTo(savedProject.getProjectId());
        assertThat(response.name()).isEqualTo("프로젝트 A");
        assertThat(response.orgId()).isEqualTo(org.getOrgId());
    }

    @Test
    @DisplayName("삭제된 프로젝트는 단건 조회할 수 없다")
    void getProjectFailsWhenDeleted() {
        Org org = createOrg("삭제 조회 조직");
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));
        savedProject.delete(SYSTEM_ACTOR);

        assertThatThrownBy(() -> projectService.getProject(savedProject.getProjectId()))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00001");
    }

    @Test
    @DisplayName("삭제되지 않은 프로젝트만 목록 조회된다")
    void getProjects() {
        Org org = createOrg("목록 조직");
        Project activeProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));
        Project deletedProject = projectRepository.save(Project.create(
                "프로젝트 B",
                "설명",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31),
                org,
                SYSTEM_ACTOR
        ));
        deletedProject.delete(SYSTEM_ACTOR);

        assertThat(projectService.getProjects())
                .extracting(ProjectResponse::projectId)
                .containsExactly(activeProject.getProjectId());
    }

    @Test
    @DisplayName("프로젝트 정보를 수정할 수 있다")
    void updateProject() {
        Org org = createOrg("수정 조직");
        Org changedOrg = createOrg("변경 조직");
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));
        ProjectUpdateRequest request = new ProjectUpdateRequest(
                "프로젝트 B",
                "변경 설명",
                changedOrg.getOrgId(),
                ProjectStatus.ACTIVE,
                LocalDate.of(2026, 4, 5),
                LocalDate.of(2026, 5, 5)
        );

        ProjectResponse response = projectService.updateProject(savedProject.getProjectId(), request);

        assertThat(response.name()).isEqualTo("프로젝트 B");
        assertThat(response.description()).isEqualTo("변경 설명");
        assertThat(response.orgId()).isEqualTo(changedOrg.getOrgId());
        assertThat(response.status()).isEqualTo(ProjectStatus.ACTIVE);
    }

    @Test
    @DisplayName("존재하지 않는 프로젝트는 수정할 수 없다")
    void updateProjectFailsWhenNotFound() {
        Org org = createOrg("없는 프로젝트 조직");
        ProjectUpdateRequest request = new ProjectUpdateRequest(
                "프로젝트 B",
                "변경 설명",
                org.getOrgId(),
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
        Org org = createOrg("삭제 조직");
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));

        projectService.deleteProject(savedProject.getProjectId());

        Project deletedProject = projectRepository.findById(savedProject.getProjectId()).orElseThrow();
        assertThat(deletedProject.isDelYn()).isTrue();
    }

    @Test
    @DisplayName("최근 2주 업무일지가 있는 프로젝트는 삭제할 수 없다")
    void deleteProjectFailsWhenRecentWorkLogExists() {
        Org org = createOrg("업무일지 조직");
        User user = userRepository.save(User.create("홍길동", "project-delete-check@example.com", org, SYSTEM_ACTOR));
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));
        workLogRepository.save(WorkLog.create(
                user.getUserId(),
                savedProject.getProjectId(),
                LocalDate.now().minusDays(7),
                "업무일지 제목",
                "업무일지 내용",
                SYSTEM_ACTOR
        ));

        assertThatThrownBy(() -> projectService.deleteProject(savedProject.getProjectId()))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00002");
    }

    @Test
    @DisplayName("이미 삭제된 프로젝트는 삭제할 수 없다")
    void deleteProjectFailsWhenAlreadyDeleted() {
        Org org = createOrg("이미 삭제 조직");
        Project savedProject = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                org,
                SYSTEM_ACTOR
        ));
        savedProject.delete(SYSTEM_ACTOR);

        assertThatThrownBy(() -> projectService.deleteProject(savedProject.getProjectId()))
                .isInstanceOf(BizException.class)
                .hasMessage("PRJ00001");
    }

    @Test
    @DisplayName("존재하지 않는 조직이면 프로젝트를 생성할 수 없다")
    void createProjectFailsWhenOrgNotFound() {
        ProjectCreateRequest request = new ProjectCreateRequest(
                "프로젝트 A",
                "설명",
                999L,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        );

        assertThatThrownBy(() -> projectService.createProject(request))
                .isInstanceOf(BizException.class)
                .hasMessage("ORG00001");
    }

    @Test
    @DisplayName("프로젝트 생성 시 공통 감사 필드가 SYSTEM으로 기록된다")
    void createProjectSetsAuditFields() {
        Org org = createOrg("감사 조직");

        ProjectResponse response = projectService.createProject(new ProjectCreateRequest(
                "프로젝트 A",
                "설명",
                org.getOrgId(),
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        Project savedProject = projectRepository.findById(response.projectId()).orElseThrow();

        assertThat(savedProject.getCreatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedProject.getUpdatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedProject.getCreatedAt()).isNotNull();
        assertThat(savedProject.getUpdatedAt()).isNotNull();
    }

    private Org createOrg(String name) {
        return orgRepository.save(Org.create(name, LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));
    }
}
