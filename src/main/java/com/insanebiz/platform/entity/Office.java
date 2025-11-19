package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity representing an office/branch location within a tenant organization.
 * Used for multi-office architecture to track employee locations.
 */
@Entity
@Table(name = "offices",
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tenant_office_code", columnNames = {"tenant_id", "office_code"})
       },
       indexes = {
           @Index(name = "idx_tenant_id", columnList = "tenant_id"),
           @Index(name = "idx_tenant_status", columnList = "tenant_id, status")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Office extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "office_id")
    private Integer officeId;

    @Column(name = "tenant_id", nullable = false)
    private Integer tenantId;

    @Column(name = "office_code", nullable = false, length = 50)
    private String officeCode;

    @Column(name = "office_name", nullable = false, length = 200)
    private String officeName;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 100)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private RecordStatus status = RecordStatus.ACTIVE;
}
