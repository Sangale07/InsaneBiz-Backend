package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Entity representing an employee within a tenant organization.
 * Contains core employee information, organizational assignments, and employment details.
 */
@Entity
@Table(name = "employees",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_employee_id_generated", 
                           columnNames = {"tenant_id", "employee_id_generated"}),
           @UniqueConstraint(name = "uk_tenant_email", columnNames = {"tenant_id", "email"}),
           @UniqueConstraint(name = "uk_tenant_phone", columnNames = {"tenant_id", "phone_number"})
       },
       indexes = {
           @Index(name = "idx_tenant_id", columnList = "tenant_id"),
           @Index(name = "idx_tenant_office", columnList = "tenant_id, office_id"),
           @Index(name = "idx_tenant_department", columnList = "tenant_id, department_id"),
           @Index(name = "idx_tenant_status", columnList = "tenant_id, status"),
           @Index(name = "idx_email", columnList = "email")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Employee extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "employee_id_company", length = 50)
    private String employeeIdCompany;

    @Column(name = "employee_id_generated", nullable = false, length = 50)
    private String employeeIdGenerated;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_employees_department"))
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "designation_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_employees_designation"))
    private Designation designation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_employees_role"))
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "office_id", foreignKey = @ForeignKey(name = "fk_employees_office"))
    private Office office;

    @Column(name = "reporting_manager_mapping_id")
    private Long reportingManagerMappingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 50)
    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false, length = 50)
    private UserType userType = UserType.EMPLOYEE;

    @Column(name = "is_master_admin", nullable = false)
    private Boolean isMasterAdmin = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;
}
