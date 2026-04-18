package com.toy.workinglog.org.entity;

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
import java.time.LocalDateTime;

@Entity
@Table(name = "orgs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Org {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "org_id")
    private Long orgId;

    @Column(name = "org_nm", nullable = false)
    private String orgNm;

    @Column(name = "joined_at", nullable = false)
    private LocalDate joinedAt;

    @Column(name = "withdrawn_at")
    private LocalDate withdrawnAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrgStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    @Column(name = "del_yn", nullable = false)
    private boolean delYn;

    private Org(String orgNm, LocalDate joinedAt, LocalDate withdrawnAt, OrgStatus status, String actor) {
        LocalDateTime now = LocalDateTime.now();
        this.orgNm = orgNm;
        this.joinedAt = joinedAt;
        this.withdrawnAt = withdrawnAt;
        this.status = status;
        this.createdAt = now;
        this.createdBy = actor;
        this.updatedAt = now;
        this.updatedBy = actor;
        this.delYn = false;
    }

    public static Org create(String orgNm, LocalDate joinedAt, LocalDate withdrawnAt, OrgStatus status, String actor) {
        return new Org(orgNm, joinedAt, withdrawnAt, status, actor);
    }

    public void update(String orgNm, LocalDate joinedAt, LocalDate withdrawnAt, OrgStatus status, String actor) {
        this.orgNm = orgNm;
        this.joinedAt = joinedAt;
        this.withdrawnAt = withdrawnAt;
        this.status = status;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }

    public void delete(String actor) {
        this.delYn = true;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }
}
