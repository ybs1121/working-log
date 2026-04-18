package com.toy.workinglog.project.entity;

import com.toy.workinglog.org.entity.Org;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Long projectId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "org_id", nullable = false)
    private Org org;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    @Column(name = "start_at", nullable = false)
    private LocalDate startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDate endAt;

    @Column(name = "del_yn", nullable = false)
    private boolean delYn;

    private Project(String name, String description, LocalDate startAt, LocalDate endAt, Org org, String actor) {
        LocalDateTime now = LocalDateTime.now();
        this.name = name;
        this.description = description;
        this.org = org;
        this.status = ProjectStatus.WAITING;
        this.createdAt = now;
        this.createdBy = actor;
        this.updatedAt = now;
        this.updatedBy = actor;
        this.startAt = startAt;
        this.endAt = endAt;
        this.delYn = false;
    }

    public static Project create(String name, String description, LocalDate startAt, LocalDate endAt, Org org, String actor) {
        return new Project(name, description, startAt, endAt, org, actor);
    }

    public void update(String name, String description, ProjectStatus status, LocalDate startAt, LocalDate endAt, Org org, String actor) {
        this.name = name;
        this.description = description;
        this.org = org;
        this.status = status;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    public void delete(String actor) {
        this.delYn = true;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }

}
