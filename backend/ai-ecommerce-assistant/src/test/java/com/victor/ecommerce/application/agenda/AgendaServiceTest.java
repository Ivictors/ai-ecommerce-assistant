package com.victor.ecommerce.application.agenda;

import com.victor.ecommerce.domain.agenda.AgendaItem;
import com.victor.ecommerce.domain.agenda.AgendaRecurrence;
import com.victor.ecommerce.domain.user.User;
import com.victor.ecommerce.domain.user.UserRole;
import com.victor.ecommerce.infrastructure.persistence.user.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AgendaServiceTest {
    private static final Instant START = Instant.parse("2026-12-02T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(START, ZoneOffset.UTC);
    private final AgendaItemRepository items = mock(AgendaItemRepository.class);
    private final AgendaChangeRepository changes = mock(AgendaChangeRepository.class);
    private final AgendaAudit audit = mock(AgendaAudit.class);
    private final UserRepository users = mock(UserRepository.class);
    private final AgendaService service = new AgendaService(items, changes, audit, users, CLOCK);
    private final User user = new User("Owner", "owner@example.test", "hash", UserRole.USER);

    @Test
    void ambiguousOrInvalidTimezoneIsRejectedBeforeDrafting() {
        assertThrows(IllegalArgumentException.class, () -> service.draftCreate(1L, entry("Not/AZone")));
        verifyNoInteractions(changes);
    }

    @Test
    void overlappingItemsAreRejectedDeterministically() {
        AgendaItem existing = new AgendaItem(user, "Existing", null, START, START.plusSeconds(3600),
                "UTC", AgendaRecurrence.NONE, null, null, START);
        when(items.findOverlapping(1L, START, START.plusSeconds(1800))).thenReturn(List.of(existing));

        assertThrows(AgendaConflictException.class, () -> service.draftCreate(1L, entry("UTC")));
        verify(changes, never()).persist(any());
    }

    @Test
    void creationIsOnlyPersistedAfterExplicitExecution() {
        AgendaChangeDraft draft = service.draftCreate(1L, entry("UTC"));

        verify(changes).persist(draft);
        verifyNoInteractions(users, audit);
    }

    @Test
    void tokenMustBelongToAuthenticatedOwner() {
        UUID token = UUID.randomUUID();
        when(changes.findByConfirmationTokenAndUserId(token, 1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.execute(1L, token));
        verifyNoInteractions(users, audit);
    }

    private AgendaService.AgendaEntry entry(String zone) {
        return new AgendaService.AgendaEntry("Study", "Java", START, START.plusSeconds(1800), zone,
                AgendaRecurrence.WEEKLY, START.plusSeconds(86400 * 30), 15);
    }
}
