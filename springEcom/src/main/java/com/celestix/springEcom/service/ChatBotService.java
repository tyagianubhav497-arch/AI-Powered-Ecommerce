package com.celestix.springEcom.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ai.document.Document;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;


import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@Service
public class ChatBotService {
    @Autowired
    ResourceLoader resourceLoader;
    @Autowired
    VectorStore vectorStore;
    @Autowired
    ChatClient chatClient;
    public String getBotResponse(String message) {
        try {
            String promptStringTemplate = Files.readString(
                    resourceLoader.getResource("classpath:ChatBotPromot.st")
                            .getFile()
                            .toPath()

            );
            String context = fetchSemanticContext(message);
            PromptTemplate promptTemplate = PromptTemplate.builder()
                    .template(promptStringTemplate)
                    .variables(Map.of(
                            "userQuery", message,
                            "context", context
                    ))
                    .build();
            return chatClient.prompt(promptTemplate.create()).call().content();

        } catch (IOException e) {
            return e.getMessage() + "bot failed";
        }
    }


    private String fetchSemanticContext(String message) {
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(message)
                        .topK(5)
                        .similarityThreshold(0.0f)
                        .build()
        );
        StringBuilder context =  new StringBuilder();
        for (Document document : documents) {
            context.append(document.getFormattedContent()).append("\n");
        }
        return context.toString();
    }
}
