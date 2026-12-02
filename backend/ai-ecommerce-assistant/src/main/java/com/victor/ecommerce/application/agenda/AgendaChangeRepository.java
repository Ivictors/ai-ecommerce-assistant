package com.victor.ecommerce.application.agenda;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AgendaChangeRepository {
    void persist(AgendaChangeDraft draft);
    Optional<AgendaChangeDraft> findByConfirmationTokenAndUserId(UUID token, Long userId);
    void markExecuted(AgendaChangeDraft draft, Instant executedAt, Long agendaItemId);
}
