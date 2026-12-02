package com.victor.ecommerce.application.agenda;

import com.victor.ecommerce.domain.agenda.AgendaRecurrence;

import java.time.Instant;
import java.util.UUID;

public record AgendaChangeDraft(
        UUID confirmationToken,
        Long userId,
        AgendaChangeOperation operation,
        Long agendaItemId,
        String title,
        String description,
        Instant startAt,
        Instant endAt,
        String timeZone,
        AgendaRecurrence recurrence,
        Instant recurrenceEndAt,
        Integer reminderMinutesBefore,
        boolean executed
) {
    public AgendaChangeDraft forExecution() {
        return new AgendaChangeDraft(confirmationToken, userId, operation, agendaItemId, title, description,
                startAt, endAt, timeZone, recurrence, recurrenceEndAt, reminderMinutesBefore, true);
    }
}
