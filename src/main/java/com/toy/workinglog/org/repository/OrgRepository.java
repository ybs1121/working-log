package com.toy.workinglog.org.repository;

import com.toy.workinglog.org.entity.Org;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrgRepository extends JpaRepository<Org, Long> {

    Optional<Org> findByOrgIdAndDelYnFalse(Long orgId);

    List<Org> findAllByDelYnFalse();
}
