package com.novastack.promptpulse;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PromptpulseApplication {

    public static void main(String[] args) {
        SpringApplication.run(PromptpulseApplication.class, args);
    }

    @Bean
    CommandLineRunner showTools(ToolCallbackProvider provider) {
        return args -> {
            var tools = provider.getToolCallbacks();
            System.out.println(">>> MCP tools visible: " + tools.length);
            for (var t : tools) {
                System.out.println(">>> " + t.getToolDefinition().name());
            }
        };
    }
}