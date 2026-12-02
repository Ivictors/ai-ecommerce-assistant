package com.victor.ecommerce.infrastructure.persistence.idea;

import com.victor.ecommerce.application.idea.IdeaQuestionRepository;
import com.victor.ecommerce.domain.idea.IdeaQuestion;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheIdeaQuestionRepository implements IdeaQuestionRepository, PanacheRepository<IdeaQuestion> {
    @Override public void persist(IdeaQuestion question) { PanacheRepository.super.persist(question); }
    @Override public Optional<IdeaQuestion> findByIdAndWorkspaceId(Long questionId, Long workspaceId) {
        return find("id = ?1 and workspace.id = ?2", questionId, workspaceId).firstResultOptional();
    }
    @Override public List<IdeaQuestion> findByWorkspaceId(Long workspaceId) {
        return find("workspace.id = ?1 order by createdAt", workspaceId).list();
    }
}
