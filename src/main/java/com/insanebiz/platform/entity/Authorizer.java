package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entity representing explicit approval authorities for specific request types.
 * Defines who can approve leave, assets, reimbursements, and travel requests.
 */
@Entity
@Table(name = "authorizers",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_employee_approval_type",
                           columnNames = {"tenant_id", "employee_id", "approval_type"})
       },
       indexes = {
           @Index(name = "idx_tenant_employee", columnList = "tenant_id, employee_id"),
           @Index(name = "idx_tenant_approval_type", columnList = "tenant_id, approval_type"),
           @Index(name = "idx_tenant_employee_status", columnList = "tenant_id, employee_id, status"),
           @Index(name = "idx_effective_dates", columnList = "effective_from, effective_to")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Authorizer extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "designation_id", foreignKey = @ForeignKey(name = "fk_authorizers_designation"))
    private Designation designation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_authorizers_department"))
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_type", nullable = false, length = 50)
    private ApprovalType approvalType;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecordStatus status = RecordStatus.ACTIVE;
}
