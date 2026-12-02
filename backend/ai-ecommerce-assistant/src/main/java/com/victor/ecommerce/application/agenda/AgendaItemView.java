package com.victor.ecommerce.application.agenda;

import com.victor.ecommerce.domain.agenda.AgendaItem;

import java.time.Instant;

public record AgendaItemView(Long id, String title, String description, Instant startAt, Instant endAt,
                             String timeZone, String recurrence, Instant recurrenceEndAt,
                             Integer reminderMinutesBefore, boolean cancelled) {
    public static AgendaItemView from(AgendaItem item) {
        return new AgendaItemView(item.getId(), item.getTitle(), item.getDescription(), item.getStartAt(),
                item.getEndAt(), item.getTimeZone(), item.getRecurrence().name(), item.getRecurrenceEndAt(),
                item.getReminderMinutesBefore(), item.isCancelled());
    }
}
