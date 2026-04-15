package com.toy.workinglog.workinglog.repository;

import com.toy.workinglog.workinglog.entity.WorkingLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkingLogRepository extends JpaRepository<WorkingLog, Long> {
    boolean existsByUserId(Long userId);
}
