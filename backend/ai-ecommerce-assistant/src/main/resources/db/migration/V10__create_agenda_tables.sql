CREATE TABLE agenda_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    time_zone VARCHAR(64) NOT NULL,
    recurrence VARCHAR(10) NOT NULL,
    recurrence_end_at TIMESTAMPTZ,
    reminder_minutes_before INTEGER,
    cancelled_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_agenda_interval CHECK (end_at > start_at),
    CONSTRAINT chk_agenda_recurrence CHECK (recurrence IN ('NONE', 'DAILY', 'WEEKLY', 'MONTHLY')),
    CONSTRAINT chk_agenda_reminder CHECK (reminder_minutes_before IS NULL OR reminder_minutes_before >= 0)
);

CREATE INDEX idx_agenda_items_user_start ON agenda_items (user_id, start_at);

CREATE TABLE agenda_change_drafts (
    id BIGSERIAL PRIMARY KEY,
    confirmation_token UUID NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES users(id),
    operation VARCHAR(10) NOT NULL,
    agenda_item_id BIGINT,
    title VARCHAR(200),
    description VARCHAR(2000),
    start_at TIMESTAMPTZ,
    end_at TIMESTAMPTZ,
    time_zone VARCHAR(64),
    recurrence VARCHAR(10),
    recurrence_end_at TIMESTAMPTZ,
    reminder_minutes_before INTEGER,
    executed_at TIMESTAMPTZ,
    executed_item_id BIGINT,
    CONSTRAINT chk_agenda_change_operation CHECK (operation IN ('CREATE', 'UPDATE', 'DELETE'))
);

CREATE TABLE agenda_audit (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    operation VARCHAR(10) NOT NULL,
    agenda_item_id BIGINT NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_agenda_audit_operation CHECK (operation IN ('CREATE', 'UPDATE', 'DELETE'))
);
