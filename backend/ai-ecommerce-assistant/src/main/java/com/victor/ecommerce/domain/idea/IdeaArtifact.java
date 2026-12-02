package com.victor.ecommerce.domain.idea;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "idea_artifacts")
public class IdeaArtifact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    private IdeaWorkspace workspace;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IdeaArtifactKind kind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private IdeaArtifactSource source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private IdeaArtifactState state;

    @Column(nullable = false, length = 4000)
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected IdeaArtifact() {
    }

    public IdeaArtifact(IdeaWorkspace workspace, IdeaArtifactKind kind, IdeaArtifactSource source,
                        IdeaArtifactState state, String content, Instant now) {
        this.workspace = Objects.requireNonNull(workspace, "workspace");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.source = Objects.requireNonNull(source, "source");
        this.state = Objects.requireNonNull(state, "state");
        this.content = requireText(content, "content");
        this.createdAt = Objects.requireNonNull(now, "now");
        this.updatedAt = now;
    }

    public void edit(String content, Instant now) {
        if (state == IdeaArtifactState.ARCHIVED || state == IdeaArtifactState.REJECTED) {
            throw new IllegalStateException("Closed idea artifacts cannot be edited");
        }
        this.content = requireText(content, "content");
        this.updatedAt = Objects.requireNonNull(now, "now");
    }

    public void approve(Instant now) {
        requireSuggestion();
        requireDraft();
        state = IdeaArtifactState.APPROVED;
        updatedAt = Objects.requireNonNull(now, "now");
    }

    public void reject(Instant now) {
        requireSuggestion();
        requireDraft();
        state = IdeaArtifactState.REJECTED;
        updatedAt = Objects.requireNonNull(now, "now");
    }

    public void archive(Instant now) {
        if (state == IdeaArtifactState.ARCHIVED) return;
        state = IdeaArtifactState.ARCHIVED;
        updatedAt = Objects.requireNonNull(now, "now");
    }

    public Long getId() { return id; }
    public IdeaWorkspace getWorkspace() { return workspace; }
    public IdeaArtifactKind getKind() { return kind; }
    public IdeaArtifactSource getSource() { return source; }
    public IdeaArtifactState getState() { return state; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    private void requireSuggestion() {
        if (source != IdeaArtifactSource.ASSISTANT_SUGGESTION) {
            throw new IllegalStateException("Owner facts cannot be approved or rejected as suggestions");
        }
    }

    private void requireDraft() {
        if (state != IdeaArtifactState.DRAFT) {
            throw new IllegalStateException("Only draft artifacts can change decision state");
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
