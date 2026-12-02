package com.victor.ecommerce.presentation.rest.chat;

import com.victor.ecommerce.application.chat.ChatApplicationService;
import com.victor.ecommerce.application.chat.EnglishCoachingOptions;
import com.victor.ecommerce.application.chat.EnglishCorrectionIntensity;
import com.victor.ecommerce.application.chat.EnglishExplanationLanguage;
import com.victor.ecommerce.application.chat.EnglishCoachingMode;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api/chat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.TEXT_PLAIN)
@RolesAllowed("USER")
public class ChatResource {

    private final ChatApplicationService chatService;

    public ChatResource(ChatApplicationService chatService) {
        this.chatService = chatService;
    }

    @POST
    public ChatResponse chat(
            @QueryParam("conversationId") Long conversationId,
            String message,
            @QueryParam("mode") String mode,
            @QueryParam("coachingMode") String coachingMode,
            @QueryParam("correctionIntensity") String correctionIntensity,
            @QueryParam("explanationLanguage") String explanationLanguage) {

        if (conversationId == null) {
            throw new BadRequestException("conversationId is required");
        }

        return chatService.chat(conversationId, message,
                coachingOptions(mode, coachingMode, correctionIntensity, explanationLanguage),
                "IDEA_REFINEMENT".equalsIgnoreCase(mode));
    }

    public ChatResponse chat(Long conversationId, String message) {
        return chat(conversationId, message, null, null, null, null);
    }

    private EnglishCoachingOptions coachingOptions(String mode, String coachingMode, String intensity, String language) {
        if (mode == null || mode.isBlank()) return null;
        if ("IDEA_REFINEMENT".equalsIgnoreCase(mode)) return null;
        if (!"ENGLISH_COACHING".equalsIgnoreCase(mode)) {
            throw new BadRequestException("Unsupported chat mode");
        }
        try {
            return new EnglishCoachingOptions(
                    coachingMode == null ? EnglishCoachingMode.CORRECTION : EnglishCoachingMode.valueOf(coachingMode.toUpperCase()),
                    intensity == null ? EnglishCorrectionIntensity.BALANCED : EnglishCorrectionIntensity.valueOf(intensity.toUpperCase()),
                    language == null ? EnglishExplanationLanguage.PORTUGUESE : EnglishExplanationLanguage.valueOf(language.toUpperCase()));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Invalid English coaching options");
        }
    }
}
