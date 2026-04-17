package com.toy.workinglog.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    @Column(name = "del_yn", nullable = false)
    private boolean delYn;

    private User(String name, String email) {
        this.name = name;
        this.email = email;
        this.delYn = false;
    }

    public static User create(String name, String email) {
        return new User(name, email);
    }

    public void update(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public void delete() {
        this.delYn = true;
    }

}
