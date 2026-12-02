package com.victor.ecommerce.domain.agenda;

import com.victor.ecommerce.domain.user.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "agenda_items")
public class AgendaItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    @Column(name = "time_zone", nullable = false, length = 64)
    private String timeZone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AgendaRecurrence recurrence;

    @Column(name = "recurrence_end_at")
    private Instant recurrenceEndAt;

    @Column(name = "reminder_minutes_before")
    private Integer reminderMinutesBefore;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected AgendaItem() {
    }

    public AgendaItem(User user, String title, String description, Instant startAt, Instant endAt,
                      String timeZone, AgendaRecurrence recurrence, Instant recurrenceEndAt,
                      Integer reminderMinutesBefore, Instant now) {
        this.user = Objects.requireNonNull(user, "user");
        this.title = requireText(title, "title");
        this.description = description;
        this.startAt = Objects.requireNonNull(startAt, "startAt");
        this.endAt = Objects.requireNonNull(endAt, "endAt");
        if (!endAt.isAfter(startAt)) {
            throw new IllegalArgumentException("endAt must be after startAt");
        }
        this.timeZone = requireText(timeZone, "timeZone");
        this.recurrence = Objects.requireNonNull(recurrence, "recurrence");
        if (recurrenceEndAt != null && recurrenceEndAt.isBefore(startAt)) {
            throw new IllegalArgumentException("recurrenceEndAt must not precede startAt");
        }
        if (reminderMinutesBefore != null && reminderMinutesBefore < 0) {
            throw new IllegalArgumentException("reminderMinutesBefore must not be negative");
        }
        this.recurrenceEndAt = recurrenceEndAt;
        this.reminderMinutesBefore = reminderMinutesBefore;
        this.createdAt = Objects.requireNonNull(now, "now");
        this.updatedAt = now;
    }

    public void cancel(Instant now) {
        if (cancelledAt != null) {
            return;
        }
        cancelledAt = Objects.requireNonNull(now, "now");
        updatedAt = now;
    }

    public void update(String title, String description, Instant startAt, Instant endAt,
                       String timeZone, AgendaRecurrence recurrence, Instant recurrenceEndAt,
                       Integer reminderMinutesBefore, Instant now) {
        if (isCancelled()) throw new IllegalStateException("Cancelled agenda items cannot be updated");
        this.title = requireText(title, "title");
        this.description = description;
        this.startAt = Objects.requireNonNull(startAt, "startAt");
        this.endAt = Objects.requireNonNull(endAt, "endAt");
        if (!endAt.isAfter(startAt)) throw new IllegalArgumentException("endAt must be after startAt");
        this.timeZone = requireText(timeZone, "timeZone");
        this.recurrence = Objects.requireNonNull(recurrence, "recurrence");
        if (recurrenceEndAt != null && recurrenceEndAt.isBefore(startAt)) {
            throw new IllegalArgumentException("recurrenceEndAt must not precede startAt");
        }
        if (reminderMinutesBefore != null && reminderMinutesBefore < 0) {
            throw new IllegalArgumentException("reminderMinutesBefore must not be negative");
        }
        this.recurrenceEndAt = recurrenceEndAt;
        this.reminderMinutesBefore = reminderMinutesBefore;
        updatedAt = Objects.requireNonNull(now, "now");
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Instant getStartAt() { return startAt; }
    public Instant getEndAt() { return endAt; }
    public String getTimeZone() { return timeZone; }
    public AgendaRecurrence getRecurrence() { return recurrence; }
    public Instant getRecurrenceEndAt() { return recurrenceEndAt; }
    public Integer getReminderMinutesBefore() { return reminderMinutesBefore; }
    public Instant getCancelledAt() { return cancelledAt; }

    public boolean isCancelled() { return cancelledAt != null; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value;
    }
}
