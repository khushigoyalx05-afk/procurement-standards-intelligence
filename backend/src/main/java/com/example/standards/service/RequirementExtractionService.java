package com.example.standards.service;

import com.example.standards.dto.RequirementExtractionResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class RequirementExtractionService {

    private final ChatClient chatClient;

    public RequirementExtractionService(
            ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public RequirementExtractionResult extractRequirements(String documentText) {

        String prompt = """
            You are an AI assistant for procurement specification analysis.

            Analyze the procurement document provided below and extract
            the important technical requirements.

            Return ONLY valid JSON in exactly this structure:

            {
              "product": "...",
              "requirements": [
                {
                  "category": "...",
                  "requirement": "..."
                }
              ]
            }

            Allowed requirement categories:
            - PRODUCT
            - APPLICATION
            - TECHNICAL_CHARACTERISTIC
            - SAFETY
            - PERFORMANCE
            - ENVIRONMENT
            - INSTALLATION

                Extraction rules:
                    - Extract only information explicitly stated in the document.
                    - Do not invent or infer requirements.
                    - Preserve important technical values, units, ratings,
                      quantities, dimensions, standards, or specifications exactly as stated.
                    - Keep each requirement as a separate item.
                    - For PRODUCT requirements, always extract the explicit product
                      description when the input identifies a product, equipment,
                      material, component, or device.
                    - A product description by itself is a valid PRODUCT requirement.
                    - Preserve the complete product description exactly as stated,
                      including intended use, application, and qualifying phrases.
                    - Do not remove words that identify what the product is or what
                      it is intended for.
                    - Do not split a single product description into multiple
                      unrelated requirements.
                    - Do not combine unrelated requirements into one item.
                    - Do not recommend Indian Standards.
                    - Do not determine whether a requirement is legally mandatory.
                    - Do not add certification, QCO, licensing, or regulatory
                      requirements unless explicitly stated in the document.
                    - If the document contains only a product description and no
                      additional technical requirements, return that product
                      description as one PRODUCT requirement.
                    - Do not use outside knowledge.
                    - Do not add explanations outside the JSON object.
                    
            Procurement document:
            %s
            """.formatted(documentText);

        return chatClient
                .prompt()
                .user(prompt)
                .call()
                .entity(RequirementExtractionResult.class);
    }
}