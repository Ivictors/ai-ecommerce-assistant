package com.victor.ecommerce.domain.idea;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "idea_questions")
public class IdeaQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workspace_id", nullable = false)
    private IdeaWorkspace workspace;

    @Column(nullable = false, length = 2000)
    private String question;

    @Column(length = 4000)
    private String answer;

    @Column(nullable = false)
    private boolean resolved;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected IdeaQuestion() {
    }

    public IdeaQuestion(IdeaWorkspace workspace, String question, Instant now) {
        this.workspace = Objects.requireNonNull(workspace, "workspace");
        this.question = requireText(question, "question");
        this.createdAt = Objects.requireNonNull(now, "now");
        this.updatedAt = now;
    }

    public void resolve(String answer, Instant now) {
        this.answer = requireText(answer, "answer");
        this.resolved = true;
        this.updatedAt = Objects.requireNonNull(now, "now");
    }

    public Long getId() { return id; }
    public IdeaWorkspace getWorkspace() { return workspace; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public boolean isResolved() { return resolved; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
}
