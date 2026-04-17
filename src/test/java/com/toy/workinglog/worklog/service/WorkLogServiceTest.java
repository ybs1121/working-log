package com.toy.workinglog.worklog.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.project.entity.Project;
import com.toy.workinglog.project.entity.ProjectStatus;
import com.toy.workinglog.project.repository.ProjectRepository;
import com.toy.workinglog.user.entity.User;
import com.toy.workinglog.user.repository.UserRepository;
import com.toy.workinglog.worklog.dto.WorkLogCreateRequest;
import com.toy.workinglog.worklog.dto.WorkLogResponse;
import com.toy.workinglog.worklog.dto.WorkLogUpdateRequest;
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
class WorkLogServiceTest {

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private WorkLogRepository workLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    @DisplayName("업무일지를 생성할 수 있다")
    void createWorkLog() {
        User user = userRepository.save(User.create("홍길동", "worklog-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        project.update(project.getName(), project.getDescription(), ProjectStatus.ACTIVE, project.getStartAt(), project.getEndAt());

        WorkLogResponse response = workLogService.createWorkLog(new WorkLogCreateRequest(
                user.getUserId(),
                project.getProjectId(),
                LocalDate.of(2026, 4, 17),
                "업무일지 제목",
                "업무일지 내용"
        ));

        assertThat(response.workLogId()).isNotNull();
        assertThat(response.userId()).isEqualTo(user.getUserId());
        assertThat(response.projectId()).isEqualTo(project.getProjectId());
    }

    @Test
    @DisplayName("존재하지 않는 사용자이면 업무일지를 생성할 수 없다")
    void createWorkLogFailsWhenUserNotFound() {
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));

        assertThatThrownBy(() -> workLogService.createWorkLog(new WorkLogCreateRequest(
                999L,
                project.getProjectId(),
                LocalDate.of(2026, 4, 17),
                "업무일지 제목",
                "업무일지 내용"
        )))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00002");
    }

    @Test
    @DisplayName("WAITING 상태의 프로젝트에는 업무일지를 생성할 수 없다")
    void createWorkLogFailsWhenProjectWaiting() {
        User user = userRepository.save(User.create("홍길동", "waiting-project-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));

        assertThatThrownBy(() -> workLogService.createWorkLog(new WorkLogCreateRequest(
                user.getUserId(),
                project.getProjectId(),
                LocalDate.of(2026, 4, 17),
                "업무일지 제목",
                "업무일지 내용"
        )))
                .isInstanceOf(BizException.class)
                .hasMessage("WRK00002");
    }

    @Test
    @DisplayName("종료된 프로젝트에는 업무일지를 생성할 수 없다")
    void createWorkLogFailsWhenProjectEnded() {
        User user = userRepository.save(User.create("홍길동", "ended-project-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        project.update(project.getName(), project.getDescription(), ProjectStatus.ENDED, project.getStartAt(), project.getEndAt());

        assertThatThrownBy(() -> workLogService.createWorkLog(new WorkLogCreateRequest(
                user.getUserId(),
                project.getProjectId(),
                LocalDate.of(2026, 4, 17),
                "업무일지 제목",
                "업무일지 내용"
        )))
                .isInstanceOf(BizException.class)
                .hasMessage("WRK00002");
    }

    @Test
    @DisplayName("업무일지를 단건 조회할 수 있다")
    void getWorkLog() {
        User user = userRepository.save(User.create("홍길동", "get-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        project.update(project.getName(), project.getDescription(), ProjectStatus.ACTIVE, project.getStartAt(), project.getEndAt());
        WorkLog workLog = workLogRepository.save(WorkLog.create(
                user.getUserId(),
                project.getProjectId(),
                LocalDate.of(2026, 4, 17),
                "업무일지 제목",
                "업무일지 내용"
        ));

        WorkLogResponse response = workLogService.getWorkLog(workLog.getWorkLogId());

        assertThat(response.workLogId()).isEqualTo(workLog.getWorkLogId());
        assertThat(response.title()).isEqualTo("업무일지 제목");
    }

    @Test
    @DisplayName("업무일지를 목록 조회할 수 있다")
    void getWorkLogs() {
        User user = userRepository.save(User.create("홍길동", "list-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        project.update(project.getName(), project.getDescription(), ProjectStatus.ACTIVE, project.getStartAt(), project.getEndAt());
        WorkLog older = workLogRepository.save(WorkLog.create(
                user.getUserId(), project.getProjectId(), LocalDate.of(2026, 4, 16), "이전", "이전 내용"
        ));
        WorkLog newer = workLogRepository.save(WorkLog.create(
                user.getUserId(), project.getProjectId(), LocalDate.of(2026, 4, 17), "최신", "최신 내용"
        ));

        assertThat(workLogService.getWorkLogs())
                .extracting(WorkLogResponse::workLogId)
                .containsExactly(newer.getWorkLogId(), older.getWorkLogId());
    }

    @Test
    @DisplayName("업무일지를 수정할 수 있다")
    void updateWorkLog() {
        User user = userRepository.save(User.create("홍길동", "update-user@example.com"));
        User changedUser = userRepository.save(User.create("김철수", "update-user2@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        project.update(project.getName(), project.getDescription(), ProjectStatus.ACTIVE, project.getStartAt(), project.getEndAt());
        Project changedProject = projectRepository.save(Project.create(
                "프로젝트 B",
                "설명",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31)
        ));
        changedProject.update(changedProject.getName(), changedProject.getDescription(), ProjectStatus.ACTIVE, changedProject.getStartAt(), changedProject.getEndAt());
        WorkLog workLog = workLogRepository.save(WorkLog.create(
                user.getUserId(), project.getProjectId(), LocalDate.of(2026, 4, 17), "업무일지 제목", "업무일지 내용"
        ));

        WorkLogResponse response = workLogService.updateWorkLog(workLog.getWorkLogId(), new WorkLogUpdateRequest(
                changedUser.getUserId(),
                changedProject.getProjectId(),
                LocalDate.of(2026, 4, 18),
                "수정 제목",
                "수정 내용"
        ));

        assertThat(response.userId()).isEqualTo(changedUser.getUserId());
        assertThat(response.projectId()).isEqualTo(changedProject.getProjectId());
        assertThat(response.title()).isEqualTo("수정 제목");
    }

    @Test
    @DisplayName("존재하지 않는 업무일지는 수정할 수 없다")
    void updateWorkLogFailsWhenNotFound() {
        User user = userRepository.save(User.create("홍길동", "update-missing-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));

        assertThatThrownBy(() -> workLogService.updateWorkLog(999L, new WorkLogUpdateRequest(
                user.getUserId(),
                project.getProjectId(),
                LocalDate.of(2026, 4, 18),
                "수정 제목",
                "수정 내용"
        )))
                .isInstanceOf(BizException.class)
                .hasMessage("WRK00001");
    }

    @Test
    @DisplayName("업무일지를 삭제할 수 있다")
    void deleteWorkLog() {
        User user = userRepository.save(User.create("홍길동", "delete-user@example.com"));
        Project project = projectRepository.save(Project.create(
                "프로젝트 A",
                "설명",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30)
        ));
        project.update(project.getName(), project.getDescription(), ProjectStatus.ACTIVE, project.getStartAt(), project.getEndAt());
        WorkLog workLog = workLogRepository.save(WorkLog.create(
                user.getUserId(),
                project.getProjectId(),
                LocalDate.of(2026, 4, 17),
                "업무일지 제목",
                "업무일지 내용"
        ));

        workLogService.deleteWorkLog(workLog.getWorkLogId());

        assertThat(workLogRepository.findById(workLog.getWorkLogId())).isEmpty();
    }

    @Test
    @DisplayName("존재하지 않는 업무일지는 삭제할 수 없다")
    void deleteWorkLogFailsWhenNotFound() {
        assertThatThrownBy(() -> workLogService.deleteWorkLog(999L))
                .isInstanceOf(BizException.class)
                .hasMessage("WRK00001");
    }

}
