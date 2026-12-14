package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;
    private final ChatClient plainClient;   // TEST : sans session

    public AiAssistantService(ChatClient.Builder builder,
                              ChatModel chatModel,
                              SessionService sessionService,
                              ToolCallbackProvider mcpTools) {

        this.chatClient = builder
                .defaultSystem("""
                        You are the PromptPulse assistant for NovaStack.
                        Never invent database usage figures.
                        To answer about an engineer's token usage, quota or status,
                        call the getMonthlyUsage tool with the engineer's full name.
                        """)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .defaultToolCallbacks(mcpTools)
                .build();

        // TEST : même outil MCP, mais sans mémoire de session
        this.plainClient = ChatClient.builder(chatModel)
                .defaultSystem("You are the PromptPulse assistant. "
                        + "To answer about an engineer's token usage, call the getMonthlyUsage tool.")
                .defaultToolCallbacks(mcpTools)
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }

    // TEST : à supprimer après le diagnostic
    public String askPlain(String question) {
        return plainClient.prompt().user(question).call().content();
    }
}