package com.insanebiz.platform.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.util.List;

/**
 * Entity representing a tenant (company/organization) in the multi-tenant platform.
 * Each tenant has isolated data and configuration settings.
 */
@Entity
@Table(name = "tenants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tenant extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tenant_code", unique = true, nullable = false, length = 50)
    private String tenantCode;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String industry;

    @Column(name = "subscription_start")
    private LocalDate subscriptionStart;

    @Column(name = "subscription_expiry")
    private LocalDate subscriptionExpiry;

    @Column(name = "max_headcount")
    private Integer maxHeadcount;

    @Type(JsonType.class)
    @Column(name = "module_defaults", columnDefinition = "json")
    private List<String> moduleDefaults;

    @Column(name = "auto_authorizer_for_manager", nullable = false)
    private Boolean autoAuthorizerForManager = true;

    @Column(name = "multi_office_enabled", nullable = false)
    private Boolean multiOfficeEnabled = true;

    @Column(name = "employee_id_company_enabled", nullable = false)
    private Boolean employeeIdCompanyEnabled = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "tenant_status", nullable = false, length = 50)
    private TenantStatus tenantStatus = TenantStatus.ACTIVE;
}
