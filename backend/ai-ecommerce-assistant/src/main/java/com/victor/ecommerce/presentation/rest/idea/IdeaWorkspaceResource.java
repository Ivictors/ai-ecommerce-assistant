package com.victor.ecommerce.presentation.rest.idea;

import com.victor.ecommerce.application.idea.IdeaWorkspaceService;
import com.victor.ecommerce.application.security.CurrentUserService;
import com.victor.ecommerce.domain.idea.IdeaArtifactKind;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/ideas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"USER", "ADMIN"})
public class IdeaWorkspaceResource {
    private final IdeaWorkspaceService service;
    private final CurrentUserService currentUser;

    public IdeaWorkspaceResource(IdeaWorkspaceService service, CurrentUserService currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @POST
    public Response create(CreateIdeaWorkspaceRequest request) {
        require(request, request == null ? null : request.title(), "title");
        require(request, request.initialIdea(), "initialIdea");
        return Response.status(Response.Status.CREATED)
                .entity(IdeaWorkspaceResponse.from(service.create(currentUser.getUserId(), request.title(), request.initialIdea())))
                .build();
    }

    @GET
    public java.util.List<IdeaWorkspaceResponse> list() {
        return service.list(currentUser.getUserId()).stream().map(IdeaWorkspaceResponse::from).toList();
    }

    @GET
    @Path("/{workspaceId}")
    public IdeaWorkspaceResponse get(@PathParam("workspaceId") Long workspaceId) {
        return IdeaWorkspaceResponse.from(service.get(currentUser.getUserId(), workspaceId));
    }

    @POST
    @Path("/{workspaceId}/artifacts")
    public IdeaArtifactResponse addOwnerFact(@PathParam("workspaceId") Long workspaceId,
                                             CreateIdeaArtifactRequest request) {
        return IdeaArtifactResponse.from(service.addOwnerFact(currentUser.getUserId(), workspaceId,
                kind(request), content(request)));
    }

    @POST
    @Path("/{workspaceId}/suggestions")
    public IdeaArtifactResponse addSuggestion(@PathParam("workspaceId") Long workspaceId,
                                              CreateIdeaArtifactRequest request) {
        return IdeaArtifactResponse.from(service.addSuggestion(currentUser.getUserId(), workspaceId,
                kind(request), content(request)));
    }

    @PATCH
    @Path("/{workspaceId}/artifacts/{artifactId}")
    public IdeaArtifactResponse edit(@PathParam("workspaceId") Long workspaceId,
                                     @PathParam("artifactId") Long artifactId, EditIdeaArtifactRequest request) {
        require(request, request == null ? null : request.content(), "content");
        return IdeaArtifactResponse.from(service.editArtifact(currentUser.getUserId(), workspaceId, artifactId,
                request.content()));
    }

    @POST
    @Path("/{workspaceId}/artifacts/{artifactId}/approve")
    public IdeaArtifactResponse approve(@PathParam("workspaceId") Long workspaceId,
                                         @PathParam("artifactId") Long artifactId) {
        return IdeaArtifactResponse.from(service.approveArtifact(currentUser.getUserId(), workspaceId, artifactId));
    }

    @POST
    @Path("/{workspaceId}/artifacts/{artifactId}/reject")
    public IdeaArtifactResponse reject(@PathParam("workspaceId") Long workspaceId,
                                       @PathParam("artifactId") Long artifactId) {
        return IdeaArtifactResponse.from(service.rejectArtifact(currentUser.getUserId(), workspaceId, artifactId));
    }

    @POST
    @Path("/{workspaceId}/artifacts/{artifactId}/archive")
    public Response archive(@PathParam("workspaceId") Long workspaceId,
                            @PathParam("artifactId") Long artifactId) {
        service.archiveArtifact(currentUser.getUserId(), workspaceId, artifactId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{workspaceId}/artifacts/{artifactId}")
    public Response delete(@PathParam("workspaceId") Long workspaceId,
                           @PathParam("artifactId") Long artifactId) {
        service.deleteArtifact(currentUser.getUserId(), workspaceId, artifactId);
        return Response.noContent().build();
    }

    @POST
    @Path("/{workspaceId}/questions")
    public IdeaQuestionResponse addQuestion(@PathParam("workspaceId") Long workspaceId,
                                            CreateIdeaQuestionRequest request) {
        require(request, request == null ? null : request.question(), "question");
        return IdeaQuestionResponse.from(service.addQuestion(currentUser.getUserId(), workspaceId, request.question()));
    }

    @POST
    @Path("/{workspaceId}/questions/{questionId}/resolve")
    public IdeaQuestionResponse resolveQuestion(@PathParam("workspaceId") Long workspaceId,
                                                @PathParam("questionId") Long questionId,
                                                ResolveIdeaQuestionRequest request) {
        require(request, request == null ? null : request.answer(), "answer");
        return IdeaQuestionResponse.from(service.resolveQuestion(currentUser.getUserId(), workspaceId, questionId,
                request.answer()));
    }

    private static IdeaArtifactKind kind(CreateIdeaArtifactRequest request) {
        require(request, request == null ? null : request.kind(), "kind");
        try { return IdeaArtifactKind.valueOf(request.kind()); }
        catch (IllegalArgumentException exception) { throw new BadRequestException("kind is invalid"); }
    }

    private static String content(CreateIdeaArtifactRequest request) {
        require(request, request == null ? null : request.content(), "content");
        return request.content();
    }

    private static void require(Object request, String value, String field) {
        if (request == null || value == null || value.isBlank()) throw new BadRequestException(field + " is required");
    }
}
