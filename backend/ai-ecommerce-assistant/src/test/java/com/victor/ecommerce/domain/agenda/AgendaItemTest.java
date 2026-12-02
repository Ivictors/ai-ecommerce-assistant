package com.victor.ecommerce.domain.agenda;

import com.victor.ecommerce.domain.user.User;
import com.victor.ecommerce.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AgendaItemTest {
    private static final Instant START = Instant.parse("2026-12-02T10:00:00Z");
    private final User user = new User("Owner", "owner@example.test", "hash", UserRole.USER);

    @Test
    void rejectsAnInvalidInterval() {
        assertThrows(IllegalArgumentException.class, () -> item(START, START));
    }

    @Test
    void preservesTimezoneRecurrenceAndReminder() {
        AgendaItem item = new AgendaItem(user, "Study", "Java", START, START.plusSeconds(3600),
                "America/Sao_Paulo", AgendaRecurrence.WEEKLY, START.plusSeconds(86400 * 30), 15, START);

        assertEquals("America/Sao_Paulo", item.getTimeZone());
        assertEquals(AgendaRecurrence.WEEKLY, item.getRecurrence());
        assertEquals(15, item.getReminderMinutesBefore());
    }

    @Test
    void cancellationIsIdempotentAndPreventsUpdate() {
        AgendaItem item = item(START, START.plusSeconds(3600));
        item.cancel(START.plusSeconds(1));
        item.cancel(START.plusSeconds(2));

        assertEquals(START.plusSeconds(1), item.getCancelledAt());
        assertThrows(IllegalStateException.class, () -> item.update("Changed", null, START,
                START.plusSeconds(3600), "UTC", AgendaRecurrence.NONE, null, null, START));
    }

    private AgendaItem item(Instant start, Instant end) {
        return new AgendaItem(user, "Study", null, start, end, "UTC", AgendaRecurrence.NONE, null, null, start);
    }
}
