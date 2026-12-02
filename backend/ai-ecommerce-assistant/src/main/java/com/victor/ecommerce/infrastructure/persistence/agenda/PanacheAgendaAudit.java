package com.victor.ecommerce.infrastructure.persistence.agenda;

import com.victor.ecommerce.application.agenda.AgendaAudit;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;

@ApplicationScoped
public class PanacheAgendaAudit implements AgendaAudit, PanacheRepository<AgendaAuditRecord> {
    @Override public void record(Long userId, String operation, Long agendaItemId, Instant occurredAt) {
        persist(new AgendaAuditRecord(userId, operation, agendaItemId, occurredAt));
    }
}
