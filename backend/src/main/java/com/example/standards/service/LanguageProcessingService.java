package com.example.standards.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class LanguageProcessingService {

    private final ChatClient chatClient;
    public boolean isEnglish(String query) {
        return query.matches("^[\\x00-\\x7F]*$");
    }

    public String normalizeQuery(String query) {

        if (isEnglish(query)) {
            return query;
        }

        return translateToEnglish(query);
    }

    public LanguageProcessingService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String translateToEnglish(String query) {

        String prompt = """
                You are a language normalization assistant for an
                Indian Standards recommendation system.

                User query:
                %s

                Task:
                - If the query is already in English, return it unchanged.
                - If it is in another language, translate it into English.
                - Preserve technical terms, product names, standard numbers,
                  measurements, units, and abbreviations exactly where possible.
                - Do not add information.
                - Do not explain the translation.
                - Return ONLY the normalized English query.
                """.formatted(query);

        return chatClient
                .prompt()
                .user(prompt)
                .call()
                .content()
                .trim();
    }
}