package com.toy.workinglog.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    @Column(name = "start_at", nullable = false)
    private LocalDate startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDate endAt;

    @Column(name = "del_yn", nullable = false)
    private boolean delYn;

    private Project(String name, String description, LocalDate startAt, LocalDate endAt) {
        this.name = name;
        this.description = description;
        this.status = ProjectStatus.WAITING;
        this.startAt = startAt;
        this.endAt = endAt;
        this.delYn = false;
    }

    public static Project create(String name, String description, LocalDate startAt, LocalDate endAt) {
        return new Project(name, description, startAt, endAt);
    }

    public void update(String name, String description, ProjectStatus status, LocalDate startAt, LocalDate endAt) {
        this.name = name;
        this.description = description;
        this.status = status;
        this.startAt = startAt;
        this.endAt = endAt;
    }

    public void delete() {
        this.delYn = true;
    }

}
