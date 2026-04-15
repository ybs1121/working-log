package com.toy.workinglog.workinglog.entity;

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

@Getter
@Entity
@Table(name = "working_logs")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkingLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long projectId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(nullable = false)
    private LocalDate workDate;

    @Column(nullable = false)
    private Integer weekOfYear;

    public WorkingLog(Long projectId, Long userId, String title, String content, LocalDate workDate, Integer weekOfYear) {
        this.projectId = projectId;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.workDate = workDate;
        this.weekOfYear = weekOfYear;
    }

    public void update(Long projectId, Long userId, String title, String content, LocalDate workDate, Integer weekOfYear) {
        this.projectId = projectId;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.workDate = workDate;
        this.weekOfYear = weekOfYear;
    }
}
