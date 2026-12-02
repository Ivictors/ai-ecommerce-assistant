package com.victor.ecommerce.infrastructure.persistence.agenda;

import com.victor.ecommerce.application.agenda.*;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PanacheAgendaChangeRepository implements AgendaChangeRepository, PanacheRepository<AgendaChangeDraftRecord> {
    @Override public void persist(AgendaChangeDraft draft) { PanacheRepository.super.persist(new AgendaChangeDraftRecord(draft)); }
    @Override public Optional<AgendaChangeDraft> findByConfirmationTokenAndUserId(UUID token, Long userId) {
        return find("confirmationToken = ?1 and userId = ?2", token, userId).firstResultOptional().map(AgendaChangeDraftRecord::toDraft);
    }
    @Override public void markExecuted(AgendaChangeDraft draft, Instant at, Long itemId) {
        find("confirmationToken = ?1 and userId = ?2", draft.confirmationToken(), draft.userId()).firstResultOptional()
                .ifPresent(record -> record.markExecuted(at, itemId));
    }
}
