package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entity representing reporting manager relationships with historical tracking.
 * Supports multiple managers per employee and tracks effective date ranges.
 */
@Entity
@Table(name = "reporting_managers",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_employee_effective_from",
                           columnNames = {"tenant_id", "employee_id", "effective_from"})
       },
       indexes = {
           @Index(name = "idx_tenant_employee", columnList = "tenant_id, employee_id"),
           @Index(name = "idx_tenant_manager", columnList = "tenant_id, manager_id"),
           @Index(name = "idx_tenant_employee_status", columnList = "tenant_id, employee_id, status"),
           @Index(name = "idx_effective_dates", columnList = "effective_from, effective_to")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReportingManager extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "manager_id", nullable = false)
    private Long managerId;

    @Column(name = "employee_designation_id")
    private Integer employeeDesignationId;

    @Column(name = "manager_designation_id")
    private Integer managerDesignationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_reporting_managers_department"))
    private Department department;

    @Column(name = "hierarchy_level", nullable = false)
    private Integer hierarchyLevel = 1;

    @Column(name = "is_default_manager", nullable = false)
    private Boolean isDefaultManager = false;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecordStatus status = RecordStatus.ACTIVE;
}
