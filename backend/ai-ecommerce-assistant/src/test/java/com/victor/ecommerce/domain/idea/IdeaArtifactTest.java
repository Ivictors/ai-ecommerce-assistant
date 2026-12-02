package com.victor.ecommerce.domain.idea;

import com.victor.ecommerce.domain.user.User;
import com.victor.ecommerce.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class IdeaArtifactTest {
    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z");
    private final User user = new User("Owner", "owner@example.test", "hash", UserRole.USER);
    private final IdeaWorkspace workspace = new IdeaWorkspace(user, "Project", NOW);

    @Test
    void assistantSuggestionMustBeApprovedExplicitly() {
        IdeaArtifact artifact = new IdeaArtifact(workspace, IdeaArtifactKind.OBJECTIVE,
                IdeaArtifactSource.ASSISTANT_SUGGESTION, IdeaArtifactState.DRAFT, "Clarify the objective", NOW);

        artifact.approve(NOW.plusSeconds(1));

        assertEquals(IdeaArtifactState.APPROVED, artifact.getState());
    }

    @Test
    void ownerFactCannotBeApprovedOrRejectedAsAssistantSuggestion() {
        IdeaArtifact artifact = new IdeaArtifact(workspace, IdeaArtifactKind.IDEA,
                IdeaArtifactSource.OWNER_FACT, IdeaArtifactState.APPROVED, "My idea", NOW);

        assertThrows(IllegalStateException.class, () -> artifact.approve(NOW));
        assertThrows(IllegalStateException.class, () -> artifact.reject(NOW));
    }

    @Test
    void rejectedSuggestionCannotBeEditedOrApprovedAgain() {
        IdeaArtifact artifact = new IdeaArtifact(workspace, IdeaArtifactKind.RISK,
                IdeaArtifactSource.ASSISTANT_SUGGESTION, IdeaArtifactState.DRAFT, "Risk", NOW);

        artifact.reject(NOW.plusSeconds(1));

        assertThrows(IllegalStateException.class, () -> artifact.edit("Changed", NOW.plusSeconds(2)));
        assertThrows(IllegalStateException.class, () -> artifact.approve(NOW.plusSeconds(2)));
    }

    @Test
    void incompleteArtifactIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new IdeaArtifact(workspace, IdeaArtifactKind.IDEA,
                IdeaArtifactSource.OWNER_FACT, IdeaArtifactState.APPROVED, " ", NOW));
    }

    @Test
    void conflictingAssumptionsRemainSeparateForOwnerReview() {
        IdeaArtifact optimistic = new IdeaArtifact(workspace, IdeaArtifactKind.ASSUMPTION,
                IdeaArtifactSource.ASSISTANT_SUGGESTION, IdeaArtifactState.DRAFT, "Demand will grow", NOW);
        IdeaArtifact cautious = new IdeaArtifact(workspace, IdeaArtifactKind.ASSUMPTION,
                IdeaArtifactSource.ASSISTANT_SUGGESTION, IdeaArtifactState.DRAFT, "Demand may remain flat", NOW);

        assertNotEquals(optimistic.getContent(), cautious.getContent());
        assertEquals(IdeaArtifactState.DRAFT, optimistic.getState());
        assertEquals(IdeaArtifactState.DRAFT, cautious.getState());
    }
}
