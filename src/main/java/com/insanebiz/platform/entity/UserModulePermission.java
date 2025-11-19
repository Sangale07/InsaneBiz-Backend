package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entity representing user-level permission overrides.
 * Allows granting specific permissions to individual users beyond their designation defaults.
 */
@Entity
@Table(name = "user_module_permissions",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_user_module",
                           columnNames = {"tenant_id", "user_id", "module_name"})
       },
       indexes = {
           @Index(name = "idx_tenant_user", columnList = "tenant_id, user_id"),
           @Index(name = "idx_tenant_module", columnList = "tenant_id, module_name")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserModulePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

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

    @Column(name = "assigned_by")
    private Integer assignedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
