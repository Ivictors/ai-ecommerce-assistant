package com.victor.ecommerce.infrastructure.ai.tools;

import com.victor.ecommerce.application.agenda.AgendaChangeDraft;
import com.victor.ecommerce.application.agenda.AgendaService;
import com.victor.ecommerce.application.agenda.AgendaService.AgendaEntry;
import com.victor.ecommerce.application.agenda.AgendaItemView;
import com.victor.ecommerce.application.security.CurrentUserService;
import com.victor.ecommerce.domain.agenda.AgendaRecurrence;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class AgendaTool {
    private final AgendaService agenda;
    private final CurrentUserService currentUser;

    public AgendaTool(AgendaService agenda, CurrentUserService currentUser) {
        this.agenda = agenda;
        this.currentUser = currentUser;
    }

    @Tool("Lists the authenticated owner's agenda items. It never changes the agenda.")
    public List<AgendaItemView> listAgenda() {
        return agenda.list(currentUser.getUserId());
    }

    @Tool("Creates a preview draft for an agenda item. It never executes the change. Ask the owner to confirm the returned token.")
    public AgendaChangeDraft draftCreate(String title, String description, String startAt, String endAt,
                                         String timeZone, String recurrence, String recurrenceEndAt,
                                         Integer reminderMinutesBefore) {
        return agenda.draftCreate(currentUser.getUserId(), entry(title, description, startAt, endAt, timeZone,
                recurrence, recurrenceEndAt, reminderMinutesBefore));
    }

    @Tool("Creates a preview draft to update an existing agenda item. It never executes the change.")
    public AgendaChangeDraft draftUpdate(Long agendaItemId, String title, String description, String startAt,
                                         String endAt, String timeZone, String recurrence, String recurrenceEndAt,
                                         Integer reminderMinutesBefore) {
        return agenda.draftUpdate(currentUser.getUserId(), agendaItemId,
                entry(title, description, startAt, endAt, timeZone, recurrence, recurrenceEndAt,
                        reminderMinutesBefore));
    }

    @Tool("Creates a preview draft to cancel an existing agenda item. It never executes the change.")
    public AgendaChangeDraft draftDelete(Long agendaItemId) {
        return agenda.draftDelete(currentUser.getUserId(), agendaItemId);
    }

    @Tool("Executes a previously previewed agenda change only after the owner explicitly confirms its token.")
    public AgendaItemView executeConfirmedChange(String confirmationToken) {
        return agenda.execute(currentUser.getUserId(), UUID.fromString(confirmationToken));
    }

    private static AgendaEntry entry(String title, String description, String startAt, String endAt, String zone,
                                     String recurrence, String recurrenceEndAt, Integer reminder) {
        return new AgendaEntry(title, description, Instant.parse(startAt), Instant.parse(endAt), zone,
                AgendaRecurrence.valueOf(recurrence), recurrenceEndAt == null || recurrenceEndAt.isBlank()
                        ? null : Instant.parse(recurrenceEndAt), reminder);
    }
}
