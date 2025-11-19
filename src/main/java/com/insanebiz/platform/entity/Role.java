package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity representing a global role with hierarchy level and approval capabilities.
 * Roles are shared across all tenants and define approval authority.
 */
@Entity
@Table(name = "roles",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_role_name", columnNames = {"name"})
       },
       indexes = {
           @Index(name = "idx_name", columnList = "name"),
           @Index(name = "idx_status", columnList = "status"),
           @Index(name = "idx_hierarchy_level", columnList = "hierarchy_level")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Role extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "hierarchy_level", nullable = false)
    private Integer hierarchyLevel;

    @Column(name = "can_approve_leave", nullable = false)
    private Boolean canApproveLeave = false;

    @Column(name = "can_approve_asset", nullable = false)
    private Boolean canApproveAsset = false;

    @Column(name = "can_approve_reimbursement", nullable = false)
    private Boolean canApproveReimbursement = false;

    @Column(name = "can_approve_travel", nullable = false)
    private Boolean canApproveTravel = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecordStatus status = RecordStatus.ACTIVE;
}
