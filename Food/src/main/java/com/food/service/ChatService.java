package com.food.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.food.dto.ChatRequest;
import com.food.dto.response.ChatResponseDto;
import com.food.entity.Recipe;
import com.food.repository.RecipeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatService {

    private final ChatClient chatClient;
    private final RecipeRepository recipeRepository;
    private final JdbcChatMemoryRepository jdbcChatMemoryRepository;
    private final VectorStore vectorStore;


    public ChatService(ChatClient.Builder builder,
                       JdbcChatMemoryRepository jdbcChatMemoryRepository,
                       VectorStore vectorStore,
                       RecipeRepository recipeRepository) {
        this.jdbcChatMemoryRepository = jdbcChatMemoryRepository;

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .maxMessages(30)
                .build();

        this.chatClient = builder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();

        this.vectorStore = vectorStore;
        this.recipeRepository = recipeRepository;
    }

    public String chat(ChatRequest request) {
        String conversationId = UUID.randomUUID().toString();
        SystemMessage systemMessage = new SystemMessage("""
                You are supporter of Food Platform
                You should response with a formal voice
                """);

        UserMessage userMessage = new UserMessage(request.message());

        Prompt prompt = new Prompt(systemMessage, userMessage);

        return chatClient
                .prompt(prompt)
                .advisors(advisorSpec -> advisorSpec.param(
                        ChatMemory.CONVERSATION_ID, conversationId
                ))
                .call()
                .content();
    }

    public String getRecipeSuggestion(String userQuery){
        String conversationId = UUID.randomUUID().toString();
        List<String> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(userQuery)
                        .topK(3)
                        .build()

        )
                .stream()
                .map(
                        doc -> {
                            return String.format(
                                    "Name: %s. Description: %s. Link: %s",
                                    doc.getMetadata().get("recipeName"),
                                    doc.getMetadata().get("description"),
                                    doc.getMetadata().get("link")
                            );
                        }
                )
                .collect(Collectors.toList());
        String context = String.join("\n---\n", relevantDocs);
        PromptTemplate promptTemplate = new PromptTemplate(
                """
                        Bạn là Trợ lý Ẩm thực AI của Food PLatform.
                        Nhiệm vụ của bạn là đưa ra tối đa 3 gợi ý món ăn DỰA TRÊN THÔNG TIN CONTEXT DƯỚI ĐÂY.
                                                
                        Nếu thông tin context không đủ, hãy trả lời lịch sự rằng bạn không tìm thấy món phù hợp trên website.
                        Bạn phải ĐƯA KÈM LINK URL của mỗi món ăn trong phản hồi.
                                                
                        Yêu cầu của người dùng: {userQuery}
                                                
                        Context (Dữ liệu RAG tìm thấy):
                        ---
                        {context}
                        ---
                                                
                        Gợi ý của bạn:
                        """
        );
        Map<String, Object> model = Map.of(
                "context", context,
                "userQuery", userQuery
        );
        Prompt prompt = promptTemplate.create(model);
        return chatClient.prompt(prompt).advisors(advisorSpec -> advisorSpec.param(
                ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }


}