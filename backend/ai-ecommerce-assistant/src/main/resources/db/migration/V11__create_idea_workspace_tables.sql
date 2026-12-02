CREATE TABLE idea_workspaces (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_idea_workspaces_user ON idea_workspaces (user_id, updated_at DESC);

CREATE TABLE idea_artifacts (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES idea_workspaces(id) ON DELETE CASCADE,
    kind VARCHAR(20) NOT NULL,
    source VARCHAR(24) NOT NULL,
    state VARCHAR(10) NOT NULL,
    content VARCHAR(4000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_idea_artifact_kind CHECK (kind IN ('IDEA', 'OBJECTIVE', 'ASSUMPTION', 'DECISION', 'RISK', 'OPTION', 'NEXT_ACTION')),
    CONSTRAINT chk_idea_artifact_source CHECK (source IN ('OWNER_FACT', 'ASSISTANT_SUGGESTION')),
    CONSTRAINT chk_idea_artifact_state CHECK (state IN ('DRAFT', 'APPROVED', 'REJECTED', 'ARCHIVED'))
);

CREATE INDEX idx_idea_artifacts_workspace ON idea_artifacts (workspace_id, state, updated_at DESC);

CREATE TABLE idea_questions (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES idea_workspaces(id) ON DELETE CASCADE,
    question VARCHAR(2000) NOT NULL,
    answer VARCHAR(4000),
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_idea_questions_workspace ON idea_questions (workspace_id, resolved, created_at);
