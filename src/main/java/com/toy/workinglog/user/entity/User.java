package com.toy.workinglog.user.entity;

import com.toy.workinglog.org.entity.Org;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "org_id", nullable = false)
    private Org org;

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

    private User(String name, String email, Org org, String actor) {
        LocalDateTime now = LocalDateTime.now();
        this.name = name;
        this.email = email;
        this.org = org;
        this.createdAt = now;
        this.createdBy = actor;
        this.updatedAt = now;
        this.updatedBy = actor;
        this.delYn = false;
    }

    public static User create(String name, String email, Org org, String actor) {
        return new User(name, email, org, actor);
    }

    public void update(String name, String email, Org org, String actor) {
        this.name = name;
        this.email = email;
        this.org = org;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }

    public void delete(String actor) {
        this.delYn = true;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }

}
