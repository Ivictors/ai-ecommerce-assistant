package com.victor.ecommerce.presentation.rest.error;

import com.victor.ecommerce.application.idea.IdeaNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class IdeaWorkspaceNotFoundExceptionMapper implements ExceptionMapper<IdeaNotFoundException> {
    @Override
    public Response toResponse(IdeaNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND).type(MediaType.APPLICATION_JSON)
                .entity(new ApiErrorResponse("RESOURCE_NOT_FOUND", "Resource not found")).build();
    }
}
