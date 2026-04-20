package com.toy.workinglog.salary.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.service.OrgService;
import com.toy.workinglog.salary.dto.SalaryCreateRequest;
import com.toy.workinglog.salary.dto.SalaryResponse;
import com.toy.workinglog.salary.dto.SalaryUpdateRequest;
import com.toy.workinglog.salary.entity.Salary;
import com.toy.workinglog.salary.repository.SalaryRepository;
import com.toy.workinglog.user.entity.User;
import com.toy.workinglog.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    private final SalaryRepository salaryRepository;
    private final OrgService orgService;
    private final UserRepository userRepository;

    @Transactional
    public SalaryResponse createSalary(SalaryCreateRequest request) {
        Org org = orgService.getActiveOrg(request.orgId());
        User user = getActiveUser(request.userId());

        Salary salary = salaryRepository.save(Salary.create(
                org,
                user,
                request.grossAmount(),
                request.tax(),
                request.paymentDate(),
                request.paymentMonth(),
                request.salaryType(),
                SYSTEM_ACTOR
        ));

        return SalaryResponse.from(salary);
    }

    @Transactional(readOnly = true)
    public SalaryResponse getSalary(Long salaryId) {
        return SalaryResponse.from(getActiveSalary(salaryId));
    }

    @Transactional(readOnly = true)
    public List<SalaryResponse> getSalaries() {
        return salaryRepository.findAllByDelYnFalseOrderByPaymentDateDescSalaryIdDesc().stream()
                .map(SalaryResponse::from)
                .toList();
    }

    @Transactional
    public SalaryResponse updateSalary(Long salaryId, SalaryUpdateRequest request) {
        Salary salary = getActiveSalary(salaryId);
        Org org = orgService.getActiveOrg(request.orgId());
        User user = getActiveUser(request.userId());

        salary.update(
                org,
                user,
                request.grossAmount(),
                request.tax(),
                request.paymentDate(),
                request.paymentMonth(),
                request.salaryType(),
                SYSTEM_ACTOR
        );

        return SalaryResponse.from(salary);
    }

    @Transactional
    public void deleteSalary(Long salaryId) {
        Salary salary = getActiveSalary(salaryId);
        salary.delete(SYSTEM_ACTOR);
    }

    private Salary getActiveSalary(Long salaryId) {
        return salaryRepository.findBySalaryIdAndDelYnFalse(salaryId)
                .orElseThrow(() -> new BizException("SAL00001"));
    }

    private User getActiveUser(Long userId) {
        return userRepository.findByUserIdAndDelYnFalse(userId)
                .orElseThrow(() -> new BizException("USR00002"));
    }
}
