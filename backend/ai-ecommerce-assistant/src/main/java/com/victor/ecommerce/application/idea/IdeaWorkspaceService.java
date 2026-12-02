package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.*;
import com.victor.ecommerce.domain.user.User;
import com.victor.ecommerce.infrastructure.persistence.user.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class IdeaWorkspaceService {
    private final IdeaWorkspaceRepository workspaces;
    private final IdeaArtifactRepository artifacts;
    private final IdeaQuestionRepository questions;
    private final UserRepository users;
    private final Clock clock;

    @Inject
    public IdeaWorkspaceService(IdeaWorkspaceRepository workspaces, IdeaArtifactRepository artifacts,
                                IdeaQuestionRepository questions, UserRepository users) {
        this(workspaces, artifacts, questions, users, Clock.systemUTC());
    }

    IdeaWorkspaceService(IdeaWorkspaceRepository workspaces, IdeaArtifactRepository artifacts,
                         IdeaQuestionRepository questions, UserRepository users, Clock clock) {
        this.workspaces = workspaces;
        this.artifacts = artifacts;
        this.questions = questions;
        this.users = users;
        this.clock = clock;
    }

    @Transactional
    public IdeaWorkspaceView create(Long userId, String title, String initialIdea) {
        User user = users.findByIdOptional(userId).orElseThrow(IdeaWorkspaceNotFoundException::new);
        Instant now = Instant.now(clock);
        IdeaWorkspace workspace = new IdeaWorkspace(user, title, now);
        workspaces.persist(workspace);
        IdeaArtifact artifact = new IdeaArtifact(workspace, IdeaArtifactKind.IDEA, IdeaArtifactSource.OWNER_FACT,
                IdeaArtifactState.APPROVED, initialIdea, now);
        artifacts.persist(artifact);
        return view(workspace);
    }

    public List<IdeaWorkspaceView> list(Long userId) {
        return workspaces.findByUserId(userId).stream().map(this::view).toList();
    }

    public IdeaWorkspaceView get(Long userId, Long workspaceId) {
        return view(requireWorkspace(userId, workspaceId));
    }

    @Transactional
    public IdeaArtifactView addOwnerFact(Long userId, Long workspaceId, IdeaArtifactKind kind, String content) {
        IdeaWorkspace workspace = requireWorkspace(userId, workspaceId);
        IdeaArtifact artifact = new IdeaArtifact(workspace, kind, IdeaArtifactSource.OWNER_FACT,
                IdeaArtifactState.APPROVED, content, Instant.now(clock));
        artifacts.persist(artifact);
        workspace.touch(Instant.now(clock));
        return IdeaArtifactView.from(artifact);
    }

    @Transactional
    public IdeaArtifactView addSuggestion(Long userId, Long workspaceId, IdeaArtifactKind kind, String content) {
        IdeaWorkspace workspace = requireWorkspace(userId, workspaceId);
        IdeaArtifact artifact = new IdeaArtifact(workspace, kind, IdeaArtifactSource.ASSISTANT_SUGGESTION,
                IdeaArtifactState.DRAFT, content, Instant.now(clock));
        artifacts.persist(artifact);
        workspace.touch(Instant.now(clock));
        return IdeaArtifactView.from(artifact);
    }

    @Transactional
    public IdeaArtifactView editArtifact(Long userId, Long workspaceId, Long artifactId, String content) {
        IdeaArtifact artifact = requireArtifact(userId, workspaceId, artifactId);
        artifact.edit(content, Instant.now(clock));
        return IdeaArtifactView.from(artifact);
    }

    @Transactional
    public IdeaArtifactView approveArtifact(Long userId, Long workspaceId, Long artifactId) {
        IdeaArtifact artifact = requireArtifact(userId, workspaceId, artifactId);
        artifact.approve(Instant.now(clock));
        return IdeaArtifactView.from(artifact);
    }

    @Transactional
    public IdeaArtifactView rejectArtifact(Long userId, Long workspaceId, Long artifactId) {
        IdeaArtifact artifact = requireArtifact(userId, workspaceId, artifactId);
        artifact.reject(Instant.now(clock));
        return IdeaArtifactView.from(artifact);
    }

    @Transactional
    public void archiveArtifact(Long userId, Long workspaceId, Long artifactId) {
        requireArtifact(userId, workspaceId, artifactId).archive(Instant.now(clock));
    }

    @Transactional
    public void deleteArtifact(Long userId, Long workspaceId, Long artifactId) {
        artifacts.delete(requireArtifact(userId, workspaceId, artifactId));
    }

    @Transactional
    public IdeaQuestionView addQuestion(Long userId, Long workspaceId, String question) {
        IdeaWorkspace workspace = requireWorkspace(userId, workspaceId);
        IdeaQuestion item = new IdeaQuestion(workspace, question, Instant.now(clock));
        questions.persist(item);
        return IdeaQuestionView.from(item);
    }

    @Transactional
    public IdeaQuestionView resolveQuestion(Long userId, Long workspaceId, Long questionId, String answer) {
        IdeaQuestion item = questions.findByIdAndWorkspaceId(questionId, requireWorkspace(userId, workspaceId).getId())
                .orElseThrow(IdeaQuestionNotFoundException::new);
        item.resolve(answer, Instant.now(clock));
        return IdeaQuestionView.from(item);
    }

    private IdeaWorkspace requireWorkspace(Long userId, Long workspaceId) {
        return workspaces.findByIdAndUserId(workspaceId, userId).orElseThrow(IdeaWorkspaceNotFoundException::new);
    }

    private IdeaArtifact requireArtifact(Long userId, Long workspaceId, Long artifactId) {
        requireWorkspace(userId, workspaceId);
        return artifacts.findByIdAndWorkspaceId(artifactId, workspaceId).orElseThrow(IdeaArtifactNotFoundException::new);
    }

    private IdeaWorkspaceView view(IdeaWorkspace workspace) {
        List<IdeaArtifactView> artifactViews = artifacts.findByWorkspaceId(workspace.getId()).stream()
                .map(IdeaArtifactView::from).toList();
        List<IdeaQuestionView> questionViews = questions.findByWorkspaceId(workspace.getId()).stream()
                .filter(question -> !question.isResolved()).map(IdeaQuestionView::from).toList();
        return IdeaWorkspaceView.from(workspace, artifactViews, questionViews);
    }
}
