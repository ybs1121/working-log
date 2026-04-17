package com.toy.workinglog.user.repository;

import com.toy.workinglog.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);

    Optional<User> findByUserIdAndDelYnFalse(Long userId);

    List<User> findAllByDelYnFalse();
}
