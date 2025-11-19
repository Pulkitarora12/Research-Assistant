package com.research.assistant.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.research.assistant.entity.GeminiResponse;
import com.research.assistant.entity.ResearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import reactor.util.retry.Retry;

import java.net.URI;
import java.time.Duration;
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
        this.mapper = mapper;

        // FIX 5: "The Nuclear Option" - Disable Connection Pooling completely.
        // This mimics Postman's behavior of opening a fresh connection for every request.
        // It solves 503s caused by stale/dead connections in the pool.
        ConnectionProvider provider = ConnectionProvider.newConnection();

        HttpClient httpClient = HttpClient.create(provider)
                .protocol(reactor.netty.http.HttpProtocol.HTTP11) // Keep HTTP/1.1
                .responseTimeout(Duration.ofSeconds(60));

        this.client = builder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    public String processContent(ResearchRequest request) {
        String prompt = buildPrompt(request);

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

        String cleanUrl = geminiApiUrl.trim();
        String cleanKey = geminiApiKey.trim();
        String fullUrl = cleanUrl + cleanKey;

        System.out.println("--- GEMINI REQUEST START ---");
        System.out.println("Target URL: " + fullUrl);

        String response = client.post()
                .uri(URI.create(fullUrl))
                .header("Content-Type", "application/json")
                // FIX 6: Add User-Agent. Some Google gateways reject requests without one.
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                // Retry logic remains essential for 503s
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                        .filter(throwable -> throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException.ServiceUnavailable))
                .block();

        System.out.println("--- GEMINI REQUEST SUCCESS ---");
        return extractTestFromResponse(response);
    }

    private String extractTestFromResponse(String response) {
        try {
            GeminiResponse geminiResponse = mapper.readValue(response, GeminiResponse.class);

            if (geminiResponse.getCandidates() != null && !geminiResponse.getCandidates().isEmpty()) {
                GeminiResponse.Candidate firstCandidate = geminiResponse.getCandidates().get(0);
                if (firstCandidate.getContent() != null &&
                        firstCandidate.getContent().getParts() != null &&
                        !firstCandidate.getContent().getParts().isEmpty() &&
                        firstCandidate.getContent().getParts().get(0).getText() != null) {
                    return firstCandidate.getContent().getParts().get(0).getText();
                }
            }
            return "No content found in response";
        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage();
        }
    }

    private String buildPrompt(ResearchRequest request) {
        StringBuilder prompt = new StringBuilder();
        switch (request.getOperation()) {
            case "summarise":  //worked
                prompt.append("Provide a clear and concise summary of the following text:\n\n");
                break;
            case "suggest": //error
                prompt.append("Suggest related topics and further reading based on this text:\n\n");
                break;
            case "explain":  //worked
                prompt.append("Explain this text simply:\n\n");
                break;
            case "explainInHindi": //worked
                prompt.append("Explain this text simply in Hindi:\n\n");
                break;
            case "translate":  //worked
                prompt.append("Translate this text to simple Hindi:\n\n");
                break;
            default:
                throw new IllegalArgumentException("Unknown Operation: " + request.getOperation());
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }
}