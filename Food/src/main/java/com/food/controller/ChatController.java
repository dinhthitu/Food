package com.food.controller;

import com.food.dto.ChatRequest;
import com.food.dto.response.ApiResponse;
import com.food.dto.response.ChatResponseDto;
import com.food.service.ChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chatbot")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ChatController {
    ChatService chatService;

    @PostMapping("/recommend")
    public ApiResponse<String> recommend(@RequestParam String query) {
       return ApiResponse.<String>builder()
               .result(chatService.getRecipeSuggestion(query))
               .build();
    }

    @PostMapping("/chat")
    String chat(@RequestBody ChatRequest request) {
        return chatService.chat(request);
    }
}
