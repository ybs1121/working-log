package com.toy.workinglog.project.repository;

import com.toy.workinglog.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
