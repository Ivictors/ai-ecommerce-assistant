package com.victor.ecommerce.infrastructure.persistence.agenda;

import com.victor.ecommerce.application.agenda.AgendaItemRepository;
import com.victor.ecommerce.domain.agenda.AgendaItem;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheAgendaItemRepository implements AgendaItemRepository, PanacheRepository<AgendaItem> {
    @Override public void persist(AgendaItem item) { PanacheRepository.super.persist(item); }
    @Override public Optional<AgendaItem> findByIdAndUserId(Long id, Long userId) {
        return find("id = ?1 and user.id = ?2", id, userId).firstResultOptional();
    }
    @Override public List<AgendaItem> findOverlapping(Long userId, Instant start, Instant end) {
        return find("user.id = ?1 and cancelledAt is null and startAt < ?2 and endAt > ?3", userId, end, start).list();
    }
    @Override public List<AgendaItem> findByUserId(Long userId) { return find("user.id", userId).list(); }
}
