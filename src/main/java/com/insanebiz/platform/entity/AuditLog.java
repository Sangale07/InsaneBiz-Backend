package com.insanebiz.platform.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Entity representing centralized audit trail for all critical operations.
 * Tracks who did what, when, and captures before/after state changes.
 */
@Entity
@Table(name = "audit_log",
       indexes = {
           @Index(name = "idx_tenant_entity_type", columnList = "tenant_id, entity_type"),
           @Index(name = "idx_tenant_created_at", columnList = "tenant_id, created_at"),
           @Index(name = "idx_entity_type_id", columnList = "entity_type, entity_id"),
           @Index(name = "idx_performed_by", columnList = "performed_by")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id")
    private Integer tenantId;

    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;

    @Column(name = "entity_id", nullable = false, length = 100)
    private String entityId;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(name = "performed_by")
    private Integer performedBy;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Type(JsonType.class)
    @Column(name = "old_value", columnDefinition = "json")
    private Map<String, Object> oldValue;

    @Type(JsonType.class)
    @Column(name = "new_value", columnDefinition = "json")
    private Map<String, Object> newValue;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
