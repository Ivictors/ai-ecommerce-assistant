package com.victor.ecommerce.application.agenda;

import com.victor.ecommerce.domain.agenda.AgendaItem;

import java.util.List;
import java.util.Optional;

public interface AgendaItemRepository {
    void persist(AgendaItem item);
    Optional<AgendaItem> findByIdAndUserId(Long itemId, Long userId);
    List<AgendaItem> findOverlapping(Long userId, java.time.Instant startAt, java.time.Instant endAt);
    List<AgendaItem> findByUserId(Long userId);
}
