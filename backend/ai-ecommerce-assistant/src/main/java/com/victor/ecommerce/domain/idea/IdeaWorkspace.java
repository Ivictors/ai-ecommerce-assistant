package com.victor.ecommerce.domain.idea;

import com.victor.ecommerce.domain.user.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "idea_workspaces")
public class IdeaWorkspace {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected IdeaWorkspace() {
    }

    public IdeaWorkspace(User user, String title, Instant now) {
        this.user = Objects.requireNonNull(user, "user");
        this.title = requireText(title, "title");
        this.createdAt = Objects.requireNonNull(now, "now");
        this.updatedAt = now;
    }

    public void rename(String title, Instant now) {
        this.title = requireText(title, "title");
        this.updatedAt = Objects.requireNonNull(now, "now");
    }

    public void touch(Instant now) {
        updatedAt = Objects.requireNonNull(now, "now");
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getTitle() { return title; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
