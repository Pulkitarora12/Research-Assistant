package com.research.assistant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.research.assistant.entity.GeminiResponse;
import com.research.assistant.entity.ResearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.sql.SQLOutput;
import java.util.Map;

@Service
public class ResearchService {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final WebClient client;

    private final ObjectMapper mapper;


    public ResearchService(WebClient.Builder builder, ObjectMapper mapper) {
        this.client = builder.build();
        this.mapper = mapper;
    }

    public String processContent(ResearchRequest request) {

        //build the prompt
        String prompt = buildPrompt(request);

        //query the ai model api
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                Map.of("parts", new Object[]{
                        Map.of("text", prompt)
                })
        });

        // generation method
        //{
        //    "contents": [
        //      {
        //        "parts": [
        //          {
        //            "text": ""
        //          }
        //        ]
        //      }
        //    ]
        //  }

        String response = client.post()
                .uri(geminiApiUrl + geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        //parse the response
        //return response

        return extractTestFromResponse(response);
    }

    private String extractTestFromResponse(String response) {
        try {

            GeminiResponse geminiResponse = mapper.readValue(response, GeminiResponse.class);
            System.out.println("Method ran");

            if (geminiResponse.getCandidates() != null && !geminiResponse.getCandidates().isEmpty()) {
                GeminiResponse.Candidate firstCandidate = geminiResponse.getCandidates().get(0);

                if (firstCandidate.getContent() != null &&
                        firstCandidate.getContent().getParts() != null &&
                        !firstCandidate.getContent().getParts().isEmpty() &&
                        firstCandidate.getContent().getParts().get(0).getText() != null) {
                    return firstCandidate.getContent().getParts().get(0).getText();
                }
            }
            return "No content found";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error parsing: " + e.getMessage();
        }
    }

    private String buildPrompt(ResearchRequest request) {
        StringBuilder prompt = new StringBuilder();
        switch (request.getOperation()) {
            case "summarise":
                prompt.append("Provide a clear and concise summary in easy language of the following text in a few sentences.\n\n");
                break;
            case "suggest":
                prompt.append("Based on the following content, suggest some related topics and further reading. Format the response with clear heading and bullet points\n\n");
                break;
            case "explain":
                prompt.append("Explain the following text in the simplest way possible, as if you're talking to someone who has never heard about this topic before. Use everyday words and short sentences.\n\n");
                break;
            case "explainInHindi":
                prompt.append("Explain the following text in the simplest way possible in hindi language, as if you're talking to someone who has never heard about this topic before. Use everyday words and short sentences.\n\n");
                break;
            case "translate":
                prompt.append("Translate the following text into simple Hindi that anyone can understand. Use everyday Hindi words.\n\n");
                break;
            default :
                throw new IllegalArgumentException("Unknown Operation : " + request.getOperation());
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }
}
