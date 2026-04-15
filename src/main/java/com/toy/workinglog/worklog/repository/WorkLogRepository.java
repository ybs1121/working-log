package com.toy.workinglog.worklog.repository;

import com.toy.workinglog.worklog.entity.WorkLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {
}
