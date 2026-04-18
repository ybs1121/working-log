package com.toy.workinglog.worklog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_logs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "worklog_id")
    private Long workLogId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    private WorkLog(Long userId, Long projectId, LocalDate workDate, String title, String content, String actor) {
        LocalDateTime now = LocalDateTime.now();
        this.userId = userId;
        this.projectId = projectId;
        this.workDate = workDate;
        this.title = title;
        this.content = content;
        this.createdAt = now;
        this.createdBy = actor;
        this.updatedAt = now;
        this.updatedBy = actor;
    }

    public static WorkLog create(Long userId, Long projectId, LocalDate workDate, String title, String content, String actor) {
        return new WorkLog(userId, projectId, workDate, title, content, actor);
    }

    public void update(Long userId, Long projectId, LocalDate workDate, String title, String content, String actor) {
        this.userId = userId;
        this.projectId = projectId;
        this.workDate = workDate;
        this.title = title;
        this.content = content;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }
}
