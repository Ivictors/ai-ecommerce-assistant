package com.victor.ecommerce.application.agenda;

import java.time.Instant;

public interface AgendaAudit {
    void record(Long userId, String operation, Long agendaItemId, Instant occurredAt);
}
