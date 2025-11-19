package com.insanebiz.platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Entity representing sequential counters for employee ID generation per tenant.
 * Uses optimistic locking to ensure thread-safe ID generation.
 */
@Entity
@Table(name = "tenant_sequences")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TenantSequence {

    @Id
    @Column(name = "tenant_id")
    private Integer tenantId;

    @Column(name = "last_employee_seq", nullable = false)
    private Integer lastEmployeeSeq = 0;

    @Version
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (lastEmployeeSeq == null) {
            lastEmployeeSeq = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
