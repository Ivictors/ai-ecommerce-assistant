package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.*;
import com.victor.ecommerce.domain.user.User;
import com.victor.ecommerce.domain.user.UserRole;
import com.victor.ecommerce.infrastructure.persistence.user.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IdeaWorkspaceServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z");
    private final IdeaWorkspaceRepository workspaces = mock(IdeaWorkspaceRepository.class);
    private final IdeaArtifactRepository artifacts = mock(IdeaArtifactRepository.class);
    private final IdeaQuestionRepository questions = mock(IdeaQuestionRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final IdeaWorkspaceService service = new IdeaWorkspaceService(workspaces, artifacts, questions, users,
            Clock.fixed(NOW, ZoneOffset.UTC));
    private final User user = new User("Owner", "owner@example.test", "hash", UserRole.USER);

    @Test
    void ownerFactsAreStoredAsApprovedFactsAndSuggestionsAsDrafts() {
        IdeaWorkspace workspace = new IdeaWorkspace(user, "Project", NOW);
        when(workspaces.findByIdAndUserId(1L, 7L)).thenReturn(Optional.of(workspace));

        IdeaArtifactView fact = service.addOwnerFact(7L, 1L, IdeaArtifactKind.IDEA, "Owner idea");
        IdeaArtifactView suggestion = service.addSuggestion(7L, 1L, IdeaArtifactKind.OBJECTIVE, "Suggested objective");

        assertEquals("OWNER_FACT", fact.source());
        assertEquals("APPROVED", fact.state());
        assertEquals("ASSISTANT_SUGGESTION", suggestion.source());
        assertEquals("DRAFT", suggestion.state());
        verify(artifacts, times(2)).persist(any(IdeaArtifact.class));
    }

    @Test
    void workspaceLookupAlwaysUsesAuthenticatedOwnerId() {
        when(workspaces.findByIdAndUserId(1L, 7L)).thenReturn(Optional.empty());

        assertThrows(IdeaWorkspaceNotFoundException.class, () -> service.get(7L, 1L));
        verify(workspaces).findByIdAndUserId(1L, 7L);
        verify(workspaces, never()).findByIdAndUserId(1L, 8L);
    }
}
