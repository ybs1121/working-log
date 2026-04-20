package com.toy.workinglog.salary.service;

import com.toy.workinglog.common.exception.BizException;
import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.org.entity.OrgStatus;
import com.toy.workinglog.org.repository.OrgRepository;
import com.toy.workinglog.salary.dto.SalaryCreateRequest;
import com.toy.workinglog.salary.dto.SalaryResponse;
import com.toy.workinglog.salary.dto.SalaryUpdateRequest;
import com.toy.workinglog.salary.entity.Salary;
import com.toy.workinglog.salary.entity.SalaryType;
import com.toy.workinglog.salary.repository.SalaryRepository;
import com.toy.workinglog.user.entity.User;
import com.toy.workinglog.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class SalaryServiceTest {

    private static final String SYSTEM_ACTOR = "SYSTEM";

    @Autowired
    private SalaryService salaryService;

    @Autowired
    private SalaryRepository salaryRepository;

    @Autowired
    private OrgRepository orgRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("급여를 생성할 수 있다")
    void createSalary() {
        Org org = createOrg("급여 조직");
        User user = createUser("급여 사용자", "salary-create@example.com", org);

        SalaryResponse response = salaryService.createSalary(new SalaryCreateRequest(
                org.getOrgId(),
                user.getUserId(),
                new BigDecimal("1000000.00"),
                new BigDecimal("100000.00"),
                LocalDate.of(2026, 4, 20),
                "202604",
                SalaryType.SALARY
        ));

        assertThat(response.salaryId()).isNotNull();
        assertThat(response.orgId()).isEqualTo(org.getOrgId());
        assertThat(response.userId()).isEqualTo(user.getUserId());
        assertThat(response.grossAmount()).isEqualByComparingTo("1000000.00");
        assertThat(response.tax()).isEqualByComparingTo("100000.00");
        assertThat(response.netAmount()).isEqualByComparingTo("900000.00");
        assertThat(response.paymentMonth()).isEqualTo("202604");
        assertThat(response.salaryType()).isEqualTo(SalaryType.SALARY);
    }

    @Test
    @DisplayName("존재하지 않는 조직으로 급여를 생성할 수 없다")
    void createSalaryFailsWhenOrgNotFound() {
        Org org = createOrg("사용자 조직");
        User user = createUser("급여 사용자", "salary-org-missing@example.com", org);

        assertThatThrownBy(() -> salaryService.createSalary(new SalaryCreateRequest(
                999L,
                user.getUserId(),
                new BigDecimal("1000000.00"),
                new BigDecimal("100000.00"),
                LocalDate.of(2026, 4, 20),
                "202604",
                SalaryType.BONUS
        )))
                .isInstanceOf(BizException.class)
                .hasMessage("ORG00001");
    }

    @Test
    @DisplayName("존재하지 않는 사용자로 급여를 생성할 수 없다")
    void createSalaryFailsWhenUserNotFound() {
        Org org = createOrg("급여 조직");

        assertThatThrownBy(() -> salaryService.createSalary(new SalaryCreateRequest(
                org.getOrgId(),
                999L,
                new BigDecimal("1000000.00"),
                new BigDecimal("100000.00"),
                LocalDate.of(2026, 4, 20),
                "202604",
                SalaryType.BONUS
        )))
                .isInstanceOf(BizException.class)
                .hasMessage("USR00002");
    }

    @Test
    @DisplayName("삭제되지 않은 급여만 목록 조회한다")
    void getSalaries() {
        Org org = createOrg("목록 조직");
        User user = createUser("목록 사용자", "salary-list@example.com", org);
        Salary activeSalary = salaryRepository.save(createSalaryEntity(org, user, "1000000.00", "100000.00", LocalDate.of(2026, 4, 20), "202604", SalaryType.SALARY));
        Salary deletedSalary = salaryRepository.save(createSalaryEntity(org, user, "1200000.00", "200000.00", LocalDate.of(2026, 3, 20), "202603", SalaryType.BONUS));
        deletedSalary.delete(SYSTEM_ACTOR);

        assertThat(salaryService.getSalaries())
                .extracting(SalaryResponse::salaryId)
                .containsExactly(activeSalary.getSalaryId());
    }

    @Test
    @DisplayName("급여를 수정할 수 있다")
    void updateSalary() {
        Org org = createOrg("수정 조직");
        Org changedOrg = createOrg("변경 조직");
        User user = createUser("수정 사용자", "salary-before@example.com", org);
        User changedUser = createUser("변경 사용자", "salary-after@example.com", changedOrg);
        Salary salary = salaryRepository.save(createSalaryEntity(org, user, "1000000.00", "100000.00", LocalDate.of(2026, 4, 20), "202604", SalaryType.SALARY));

        SalaryResponse response = salaryService.updateSalary(salary.getSalaryId(), new SalaryUpdateRequest(
                changedOrg.getOrgId(),
                changedUser.getUserId(),
                new BigDecimal("1500000.00"),
                new BigDecimal("150000.00"),
                LocalDate.of(2026, 5, 20),
                "202605",
                SalaryType.SALARY_BONUS
        ));

        assertThat(response.orgId()).isEqualTo(changedOrg.getOrgId());
        assertThat(response.userId()).isEqualTo(changedUser.getUserId());
        assertThat(response.grossAmount()).isEqualByComparingTo("1500000.00");
        assertThat(response.tax()).isEqualByComparingTo("150000.00");
        assertThat(response.netAmount()).isEqualByComparingTo("1350000.00");
        assertThat(response.paymentMonth()).isEqualTo("202605");
        assertThat(response.salaryType()).isEqualTo(SalaryType.SALARY_BONUS);
    }

    @Test
    @DisplayName("급여는 소프트 딜리트한다")
    void deleteSalary() {
        Org org = createOrg("삭제 조직");
        User user = createUser("삭제 사용자", "salary-delete@example.com", org);
        Salary salary = salaryRepository.save(createSalaryEntity(org, user, "1000000.00", "100000.00", LocalDate.of(2026, 4, 20), "202604", SalaryType.SALARY));

        salaryService.deleteSalary(salary.getSalaryId());

        Salary deletedSalary = salaryRepository.findById(salary.getSalaryId()).orElseThrow();
        assertThat(deletedSalary.isDelYn()).isTrue();
    }

    @Test
    @DisplayName("급여 생성 시 공통 감사 필드가 SYSTEM으로 기록된다")
    void createSalarySetsAuditFields() {
        Org org = createOrg("감사 조직");
        User user = createUser("감사 사용자", "salary-audit@example.com", org);

        SalaryResponse response = salaryService.createSalary(new SalaryCreateRequest(
                org.getOrgId(),
                user.getUserId(),
                new BigDecimal("1000000.00"),
                new BigDecimal("100000.00"),
                LocalDate.of(2026, 4, 20),
                "202604",
                SalaryType.SALARY
        ));

        Salary savedSalary = salaryRepository.findById(response.salaryId()).orElseThrow();

        assertThat(savedSalary.getCreatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedSalary.getUpdatedBy()).isEqualTo(SYSTEM_ACTOR);
        assertThat(savedSalary.getCreatedAt()).isNotNull();
        assertThat(savedSalary.getUpdatedAt()).isNotNull();
    }

    private Org createOrg(String name) {
        return orgRepository.save(Org.create(name, LocalDate.of(2026, 4, 18), null, OrgStatus.ACTIVE, SYSTEM_ACTOR));
    }

    private User createUser(String name, String email, Org org) {
        return userRepository.save(User.create(name, email, org, SYSTEM_ACTOR));
    }

    private Salary createSalaryEntity(
            Org org,
            User user,
            String grossAmount,
            String tax,
            LocalDate paymentDate,
            String paymentMonth,
            SalaryType salaryType
    ) {
        return Salary.create(
                org,
                user,
                new BigDecimal(grossAmount),
                new BigDecimal(tax),
                paymentDate,
                paymentMonth,
                salaryType,
                SYSTEM_ACTOR
        );
    }
}
