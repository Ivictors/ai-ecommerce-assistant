package com.victor.ecommerce.infrastructure.persistence.agenda;

import com.victor.ecommerce.application.agenda.AgendaChangeDraft;
import com.victor.ecommerce.application.agenda.AgendaChangeOperation;
import com.victor.ecommerce.domain.agenda.AgendaRecurrence;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "agenda_change_drafts", uniqueConstraints = @UniqueConstraint(name = "uq_agenda_change_token", columnNames = "confirmation_token"))
public class AgendaChangeDraftRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "confirmation_token", nullable = false, unique = true) private UUID confirmationToken;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private AgendaChangeOperation operation;
    @Column(name = "agenda_item_id") private Long agendaItemId;
    @Column(length = 200) private String title;
    @Column(length = 2000) private String description;
    @Column(name = "start_at") private Instant startAt;
    @Column(name = "end_at") private Instant endAt;
    @Column(name = "time_zone", length = 64) private String timeZone;
    @Enumerated(EnumType.STRING) @Column(length = 10) private AgendaRecurrence recurrence;
    @Column(name = "recurrence_end_at") private Instant recurrenceEndAt;
    @Column(name = "reminder_minutes_before") private Integer reminderMinutesBefore;
    @Column(name = "executed_at") private Instant executedAt;
    @Column(name = "executed_item_id") private Long executedItemId;

    protected AgendaChangeDraftRecord() {}
    public AgendaChangeDraftRecord(AgendaChangeDraft d) {
        confirmationToken = d.confirmationToken(); userId = d.userId(); operation = d.operation(); agendaItemId = d.agendaItemId();
        title = d.title(); description = d.description(); startAt = d.startAt(); endAt = d.endAt(); timeZone = d.timeZone();
        recurrence = d.recurrence(); recurrenceEndAt = d.recurrenceEndAt(); reminderMinutesBefore = d.reminderMinutesBefore();
    }
    public AgendaChangeDraft toDraft() { return new AgendaChangeDraft(confirmationToken, userId, operation,
            executedAt == null ? agendaItemId : executedItemId, title, description, startAt, endAt, timeZone,
            recurrence, recurrenceEndAt, reminderMinutesBefore, executedAt != null); }
    public void markExecuted(Instant at, Long itemId) { executedAt = at; executedItemId = itemId; }
}
