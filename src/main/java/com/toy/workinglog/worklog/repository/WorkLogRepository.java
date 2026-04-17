package com.toy.workinglog.worklog.repository;

import com.toy.workinglog.worklog.entity.WorkLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

    List<WorkLog> findAllByOrderByWorkDateDescWorkLogIdDesc();

    boolean existsByProjectIdAndWorkDateGreaterThanEqual(Long projectId, LocalDate workDate);
}
