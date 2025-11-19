package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity representing permission templates for designation-module combinations.
 * Defines what actions employees with a specific designation can perform in each module.
 */
@Entity
@Table(name = "designation_module_permissions",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_designation_module", 
                           columnNames = {"tenant_id", "designation_id", "module_name"})
       },
       indexes = {
           @Index(name = "idx_tenant_designation", columnList = "tenant_id, designation_id"),
           @Index(name = "idx_tenant_module", columnList = "tenant_id, module_name")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DesignationModulePermission extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "designation_id", nullable = false)
    private Integer designationId;

    @Column(name = "module_name", nullable = false, length = 100)
    private String moduleName;

    @Column(name = "can_view", nullable = false)
    private Boolean canView = false;

    @Column(name = "can_create", nullable = false)
    private Boolean canCreate = false;

    @Column(name = "can_edit", nullable = false)
    private Boolean canEdit = false;

    @Column(name = "can_apply", nullable = false)
    private Boolean canApply = false;

    @Column(name = "can_print", nullable = false)
    private Boolean canPrint = false;

    @Column(name = "can_approve", nullable = false)
    private Boolean canApprove = false;
}
