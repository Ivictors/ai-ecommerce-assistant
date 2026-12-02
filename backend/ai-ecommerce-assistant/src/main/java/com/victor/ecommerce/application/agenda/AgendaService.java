package com.victor.ecommerce.application.agenda;

import com.victor.ecommerce.domain.agenda.AgendaItem;
import com.victor.ecommerce.domain.agenda.AgendaRecurrence;
import com.victor.ecommerce.domain.user.User;
import com.victor.ecommerce.infrastructure.persistence.user.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@ApplicationScoped
public class AgendaService {
    private final AgendaItemRepository items;
    private final AgendaChangeRepository changes;
    private final AgendaAudit audit;
    private final UserRepository users;
    private final Clock clock;

    @Inject
    public AgendaService(AgendaItemRepository items, AgendaChangeRepository changes, AgendaAudit audit,
                         UserRepository users) {
        this(items, changes, audit, users, Clock.systemUTC());
    }

    AgendaService(AgendaItemRepository items, AgendaChangeRepository changes, AgendaAudit audit,
                  UserRepository users, Clock clock) {
        this.items = items;
        this.changes = changes;
        this.audit = audit;
        this.users = users;
        this.clock = clock;
    }

    public List<AgendaItemView> list(Long userId) {
        return items.findByUserId(userId).stream().map(AgendaItemView::from).toList();
    }

    @Transactional
    public AgendaChangeDraft draftCreate(Long userId, AgendaEntry entry) {
        validateEntry(entry);
        validateZone(entry.timeZone());
        ensureNoConflict(userId, entry.startAt(), entry.endAt());
        return saveDraft(userId, AgendaChangeOperation.CREATE, null, entry);
    }

    @Transactional
    public AgendaChangeDraft draftUpdate(Long userId, Long itemId, AgendaEntry entry) {
        validateEntry(entry);
        validateZone(entry.timeZone());
        requireItem(userId, itemId);
        ensureNoConflict(userId, entry.startAt(), entry.endAt(), itemId);
        return saveDraft(userId, AgendaChangeOperation.UPDATE, itemId, entry);
    }

    @Transactional
    public AgendaChangeDraft draftDelete(Long userId, Long itemId) {
        requireItem(userId, itemId);
        AgendaChangeDraft draft = new AgendaChangeDraft(UUID.randomUUID(), userId, AgendaChangeOperation.DELETE, itemId,
                null, null, null, null, null, null, null, null, false);
        changes.persist(draft);
        return draft;
    }

    @Transactional
    public AgendaItemView execute(Long userId, UUID confirmationToken) {
        AgendaChangeDraft draft = changes.findByConfirmationTokenAndUserId(confirmationToken, userId)
                .orElseThrow(() -> new IllegalArgumentException("Confirmation token is invalid"));
        if (draft.executed()) {
            return draft.agendaItemId() == null ? null : items.findByIdAndUserId(draft.agendaItemId(), userId)
                    .map(AgendaItemView::from).orElse(null);
        }
        Instant now = Instant.now(clock);
        AgendaItem item;
        if (draft.operation() == AgendaChangeOperation.CREATE) {
            User user = users.findByIdOptional(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
            item = new AgendaItem(user, draft.title(), draft.description(), draft.startAt(), draft.endAt(),
                    draft.timeZone(), draft.recurrence(), draft.recurrenceEndAt(), draft.reminderMinutesBefore(), now);
            items.persist(item);
        } else {
            item = requireItem(userId, draft.agendaItemId());
            if (draft.operation() == AgendaChangeOperation.UPDATE) {
                item.update(draft.title(), draft.description(), draft.startAt(), draft.endAt(), draft.timeZone(),
                        draft.recurrence(), draft.recurrenceEndAt(), draft.reminderMinutesBefore(), now);
            } else {
                item.cancel(now);
            }
        }
        changes.markExecuted(draft, now, item.getId());
        audit.record(userId, draft.operation().name(), item.getId(), now);
        return AgendaItemView.from(item);
    }

    private AgendaChangeDraft saveDraft(Long userId, AgendaChangeOperation operation, Long itemId, AgendaEntry e) {
        AgendaChangeDraft draft = new AgendaChangeDraft(UUID.randomUUID(), userId, operation, itemId, e.title(),
                e.description(), e.startAt(), e.endAt(), e.timeZone(), e.recurrence(), e.recurrenceEndAt(),
                e.reminderMinutesBefore(), false);
        changes.persist(draft);
        return draft;
    }

    private AgendaItem requireItem(Long userId, Long itemId) {
        return items.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Agenda item not found"));
    }

    private void ensureNoConflict(Long userId, Instant start, Instant end, Long ignoredId) {
        if (items.findOverlapping(userId, start, end).stream().anyMatch(i -> !i.isCancelled()
                && (ignoredId == null || !Objects.equals(i.getId(), ignoredId)))) {
            throw new AgendaConflictException();
        }
    }

    private void ensureNoConflict(Long userId, Instant start, Instant end) { ensureNoConflict(userId, start, end, null); }

    private static void validateEntry(AgendaEntry e) {
        if (e == null || e.startAt() == null || e.endAt() == null || e.timeZone() == null || e.recurrence() == null) {
            throw new IllegalArgumentException("Agenda entry is invalid");
        }
        if (e.title() == null || e.title().isBlank() || !e.endAt().isAfter(e.startAt())) {
            throw new IllegalArgumentException("Agenda entry is invalid");
        }
        if (e.recurrenceEndAt() != null && e.recurrenceEndAt().isBefore(e.startAt())) {
            throw new IllegalArgumentException("Agenda recurrence end is invalid");
        }
        if (e.reminderMinutesBefore() != null && e.reminderMinutesBefore() < 0) {
            throw new IllegalArgumentException("Agenda reminder is invalid");
        }
    }

    private static void validateZone(String zone) {
        try { ZoneId.of(zone); } catch (RuntimeException ex) { throw new IllegalArgumentException("Time zone is invalid", ex); }
    }

    public record AgendaEntry(String title, String description, Instant startAt, Instant endAt, String timeZone,
                              AgendaRecurrence recurrence, Instant recurrenceEndAt, Integer reminderMinutesBefore) {}
}
