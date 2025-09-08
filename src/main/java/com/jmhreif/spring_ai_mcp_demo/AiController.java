package com.jmhreif.spring_ai_mcp_demo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class AiController {
    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider mcpProvider;

    public AiController(ChatClient.Builder builder, SyncMcpToolCallbackProvider provider) {
        this.chatClient = builder
                .defaultToolCallbacks(provider.getToolCallbacks())
                .build();
        this.mcpProvider = provider;
    }

    @GetMapping("/debug/tools")
    public String debugTools() {
        var callbacks = mcpProvider.getToolCallbacks();
        StringBuilder sb = new StringBuilder("Available MCP Tools:\n");
        for (var callback : callbacks) {
            sb.append("- ").append(callback.getToolDefinition().name()).append("\n");
        }
        return sb.toString();
    }

    @GetMapping("/text2cypher")
    public String text2cypher(@RequestParam String question) {
        String cypherPrompt = """
            Question: %s
            
            Follow these steps to answer the question:
            1. Call the get_neo4j_schema tool to find nodes and relationships
            2. Generate a Cypher query to answer the question
            3. Execute the Cypher query using the read_neo4j_cypher tool
            4. Return the Cypher query you executed
            5. Return the results of the query
            """.formatted(question);

        return chatClient.prompt()
                .user(cypherPrompt)
                .call()
                .content();
    }
}
