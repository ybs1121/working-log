package com.toy.workinglog.salary.repository;

import com.toy.workinglog.salary.entity.Salary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaryRepository extends JpaRepository<Salary, Long> {

    Optional<Salary> findBySalaryIdAndDelYnFalse(Long salaryId);

    List<Salary> findAllByDelYnFalseOrderByPaymentDateDescSalaryIdDesc();
}
