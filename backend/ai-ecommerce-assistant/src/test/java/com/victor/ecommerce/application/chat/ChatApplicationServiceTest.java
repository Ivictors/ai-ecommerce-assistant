package com.victor.ecommerce.application.chat;

import com.victor.ecommerce.application.conversation.ConversationService;
import com.victor.ecommerce.application.security.CurrentUserService;
import com.victor.ecommerce.application.knowledge.KnowledgeRetriever;
import com.victor.ecommerce.application.knowledge.RetrievedKnowledge;
import com.victor.ecommerce.application.product.ProductService;
import com.victor.ecommerce.application.order.OrderService;
import com.victor.ecommerce.infrastructure.ai.dto.UserIntent;
import com.victor.ecommerce.infrastructure.ai.dto.EnglishCoachingResponse;
import com.victor.ecommerce.presentation.rest.chat.ChatResponseType;
import com.victor.ecommerce.presentation.rest.chat.EnglishCoachingData;
import com.victor.ecommerce.domain.conversation.Conversation;
import com.victor.ecommerce.infrastructure.ai.EcommerceAssistant;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;

class ChatApplicationServiceTest {

    @Test
    void test_AC006_T001T8_creatorCanUseTheOwnedConversationForChat() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        Conversation conversation = mock(Conversation.class);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversation.getId()).thenReturn(25L);
        when(conversations.findByIdForUser(25L, 7L)).thenReturn(Optional.of(conversation));
        when(assistant.classify("Hello")).thenReturn(new UserIntent("UNKNOWN", null));
        when(retriever.retrieve("Hello")).thenReturn(List.of());
        when(assistant.chat(eq("25"), any())).thenReturn("Hello");

        ChatApplicationService service = new ChatApplicationService(assistant, conversations, currentUser, retriever);

        service.chat(25L, "Hello");

        verify(conversations).findByIdForUser(25L, 7L);
        verify(assistant).chat(eq("25"), any());
    }

    @Test
    void rejectsConversationNotOwnedByAuthenticatedUser() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L))
                .thenReturn(Optional.empty());

        ChatApplicationService service = new ChatApplicationService(
                assistant,
                conversations,
                currentUser
        );

        assertThrows(
                ConversationNotFoundException.class,
                () -> service.chat(10L, "status")
        );
        verify(conversations).findByIdForUser(10L, 7L);
    }

    @Test
    void sendsRetrievedKnowledgeContextToAssistant() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        Conversation conversation = mock(Conversation.class);
        when(conversation.getId()).thenReturn(10L);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L)).thenReturn(Optional.of(conversation));
        when(retriever.retrieve("return policy")).thenReturn(List.of(new RetrievedKnowledge(1L, 1L, 0, "Seven days")));
        when(assistant.chat(any(), any())).thenReturn("answer");

        ChatApplicationService service = new ChatApplicationService(assistant, conversations, currentUser, retriever);

        service.chat(10L, "return policy");

        verify(assistant).chat(eq("10"), contains("Seven days"));
    }

    @Test
    void invalidProductLookupReturnsStructuredFallback() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        ProductService products = mock(ProductService.class);
        Conversation conversation = mock(Conversation.class);
        when(conversation.getId()).thenReturn(10L);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L)).thenReturn(Optional.of(conversation));
        when(assistant.classify("find notebook")).thenReturn(new UserIntent("PRODUCT_INFORMATION", "Notebook"));
        when(products.findByName("Notebook")).thenReturn(Optional.empty());

        ChatApplicationService service = new ChatApplicationService(assistant, conversations, currentUser,
                retriever, new IntentValidator(), products, mock(OrderService.class));

        assertEquals(ChatResponseType.FALLBACK, service.chat(10L, "find notebook").type());
    }

    @Test
    void wrapsProviderFailureDuringClassification() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        Conversation conversation = mock(Conversation.class);
        when(conversation.getId()).thenReturn(10L);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L)).thenReturn(Optional.of(conversation));
        when(assistant.classify("hello")).thenThrow(new RuntimeException("provider rejected key"));

        ChatApplicationService service = new ChatApplicationService(assistant, conversations, currentUser);

        assertThrows(AiServiceException.class, () -> service.chat(10L, "hello"));
    }

    @Test
    void wrapsProviderFailureDuringChat() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        KnowledgeRetriever retriever = mock(KnowledgeRetriever.class);
        Conversation conversation = mock(Conversation.class);
        when(conversation.getId()).thenReturn(10L);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L)).thenReturn(Optional.of(conversation));
        when(assistant.classify("hello")).thenReturn(new UserIntent("UNKNOWN", null));
        when(retriever.retrieve("hello")).thenReturn(List.of());
        when(assistant.chat(any(), any())).thenThrow(new RuntimeException("provider rejected key"));

        ChatApplicationService service = new ChatApplicationService(assistant, conversations, currentUser, retriever);

        assertThrows(AiServiceException.class, () -> service.chat(10L, "hello"));
    }

    @Test
    void returnsStructuredCoachingForMixedLanguageInput() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        Conversation conversation = mock(Conversation.class);
        when(conversation.getId()).thenReturn(10L);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L)).thenReturn(Optional.of(conversation));
        when(assistant.coachEnglish("I am estudando Java", "CORRECTION", "BALANCED", "PORTUGUESE"))
                .thenReturn(new EnglishCoachingResponse("I am estudando Java", "I am studying Java",
                        "The verb should be in English here.", List.of("I am learning Java."), "GRAMMAR_CORRECTION"));

        ChatApplicationService service = new ChatApplicationService(assistant, conversations, currentUser);

        var response = service.chat(10L, "I am estudando Java",
                new EnglishCoachingOptions(EnglishCoachingMode.CORRECTION, EnglishCorrectionIntensity.BALANCED,
                        EnglishExplanationLanguage.PORTUGUESE));

        assertEquals(ChatResponseType.ENGLISH_COACHING, response.type());
        assertEquals("I am studying Java", ((EnglishCoachingData) response.data()).correctedText());
        verify(assistant).coachEnglish("I am estudando Java", "CORRECTION", "BALANCED", "PORTUGUESE");
    }

    @Test
    void preservesUncertaintyClassificationInsteadOfTurningItIntoAnAbsoluteRule() {
        EcommerceAssistant assistant = mock(EcommerceAssistant.class);
        ConversationService conversations = mock(ConversationService.class);
        CurrentUserService currentUser = mock(CurrentUserService.class);
        Conversation conversation = mock(Conversation.class);
        when(conversation.getId()).thenReturn(10L);
        when(currentUser.getUserId()).thenReturn(7L);
        when(conversations.findByIdForUser(10L, 7L)).thenReturn(Optional.of(conversation));
        when(assistant.coachEnglish("Could be acceptable?", "CONVERSATION", "GENTLE", "ENGLISH"))
                .thenReturn(new EnglishCoachingResponse("Could be acceptable?", "Could be acceptable?",
                        "This depends on context and style.", List.of(), "UNCERTAIN"));

        var response = new ChatApplicationService(assistant, conversations, currentUser).chat(10L,
                "Could be acceptable?", new EnglishCoachingOptions(EnglishCoachingMode.CONVERSATION,
                        EnglishCorrectionIntensity.GENTLE,
                        EnglishExplanationLanguage.ENGLISH));

        assertEquals("UNCERTAIN", ((EnglishCoachingData) response.data()).classification());
    }
}
