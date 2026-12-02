package com.victor.ecommerce.infrastructure.persistence.agenda;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "agenda_audit")
public class AgendaAuditRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(name = "user_id", nullable = false) Long userId;
    @Column(nullable = false, length = 10) String operation;
    @Column(name = "agenda_item_id", nullable = false) Long agendaItemId;
    @Column(name = "occurred_at", nullable = false) Instant occurredAt;
    protected AgendaAuditRecord() {}
    public AgendaAuditRecord(Long userId, String operation, Long agendaItemId, Instant occurredAt) {
        this.userId = userId; this.operation = operation; this.agendaItemId = agendaItemId; this.occurredAt = occurredAt;
    }
}
