package com.insanebiz.platform.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.util.List;

/**
 * Entity representing a functional unit within a tenant organization.
 * Departments define module access and group employees by function.
 */
@Entity
@Table(name = "departments",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_dept_code", columnNames = {"tenant_id", "code"})
       },
       indexes = {
           @Index(name = "idx_tenant_id", columnList = "tenant_id"),
           @Index(name = "idx_tenant_status", columnList = "tenant_id, status")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Department extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 50)
    private String code;

    @Type(JsonType.class)
    @Column(name = "module_access", columnDefinition = "json")
    private List<String> moduleAccess;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecordStatus status = RecordStatus.ACTIVE;
}
