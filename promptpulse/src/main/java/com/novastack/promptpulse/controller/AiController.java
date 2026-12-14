package com.novastack.promptpulse.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.novastack.promptpulse.dto.AiAskRequest;
import com.novastack.promptpulse.dto.AiAskResponse;
import com.novastack.promptpulse.service.AiAssistantService;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService aiService;

    public AiController(AiAssistantService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest req) {
        if (req.question() == null || req.question().isBlank()
                || req.conversationId() == null || req.conversationId().isBlank()) {
            throw new IllegalArgumentException("question and conversationId are required");
        }
        String answer = aiService.ask(req.question(), req.conversationId());
        return new AiAskResponse(req.conversationId(), answer);
    }

    // 4.2 : streaming SSE
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question,
                               @RequestParam String conversationId) {
        return aiService.stream(question, conversationId);
    }


    @PostMapping("/ask-plain")
public AiAskResponse askPlain(@RequestBody AiAskRequest req) {
    return new AiAskResponse(req.conversationId(), aiService.askPlain(req.question()));
}

    
}