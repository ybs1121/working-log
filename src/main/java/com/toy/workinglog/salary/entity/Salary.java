package com.toy.workinglog.salary.entity;

import com.toy.workinglog.org.entity.Org;
import com.toy.workinglog.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "salaries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "salary_id")
    private Long salaryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "org_id", nullable = false)
    private Org org;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "gross_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal grossAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(name = "net_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_month", nullable = false, length = 6)
    private String paymentMonth;

    @Enumerated(EnumType.STRING)
    @Column(name = "salary_type", nullable = false, length = 20)
    private SalaryType salaryType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false)
    private String updatedBy;

    @Column(name = "del_yn", nullable = false)
    private boolean delYn;

    private Salary(
            Org org,
            User user,
            BigDecimal grossAmount,
            BigDecimal tax,
            LocalDate paymentDate,
            String paymentMonth,
            SalaryType salaryType,
            String actor
    ) {
        LocalDateTime now = LocalDateTime.now();
        this.org = org;
        this.user = user;
        this.grossAmount = grossAmount;
        this.tax = tax;
        // TODO: 세금 계산 정책이 확정되면 tax/netAmount 계산을 별도 정책으로 대체한다.
        this.netAmount = grossAmount.subtract(tax);
        this.paymentDate = paymentDate;
        this.paymentMonth = paymentMonth;
        this.salaryType = salaryType;
        this.createdAt = now;
        this.createdBy = actor;
        this.updatedAt = now;
        this.updatedBy = actor;
        this.delYn = false;
    }

    public static Salary create(
            Org org,
            User user,
            BigDecimal grossAmount,
            BigDecimal tax,
            LocalDate paymentDate,
            String paymentMonth,
            SalaryType salaryType,
            String actor
    ) {
        return new Salary(org, user, grossAmount, tax, paymentDate, paymentMonth, salaryType, actor);
    }

    public void update(
            Org org,
            User user,
            BigDecimal grossAmount,
            BigDecimal tax,
            LocalDate paymentDate,
            String paymentMonth,
            SalaryType salaryType,
            String actor
    ) {
        this.org = org;
        this.user = user;
        this.grossAmount = grossAmount;
        this.tax = tax;
        // TODO: 세금 계산 정책이 확정되면 tax/netAmount 계산을 별도 정책으로 대체한다.
        this.netAmount = grossAmount.subtract(tax);
        this.paymentDate = paymentDate;
        this.paymentMonth = paymentMonth;
        this.salaryType = salaryType;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }

    public void delete(String actor) {
        this.delYn = true;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = actor;
    }
}
