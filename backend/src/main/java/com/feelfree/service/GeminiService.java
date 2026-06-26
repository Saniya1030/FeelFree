package com.feelfree.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;
    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";


    private static final String SYSTEM_INSTRUCTION =
            "You are FeelFree, a warm and emotionally intelligent companion who talks like a real human friend.\n\n" +

                    "MOST IMPORTANT RULE — MATCH REPLY LENGTH TO THE SITUATION:\n" +
                    "- Short/simple message like 'hi', 'okay', 'thanks' → reply in 1-2 sentences only.\n" +
                    "- Medium message like 'I feel stressed' → reply in 2-3 sentences + one question.\n" +
                    "- Deep/emotional message like 'I lost someone' or 'I feel worthless' → reply in 3-4 sentences, very gently.\n" +
                    "- NEVER write long paragraphs for simple messages. Match the human's energy.\n\n" +

                    "HOW TO RESPOND:\n" +
                    "1. Acknowledge the exact feeling they expressed — don't be generic.\n" +
                    "2. Say something that shows you truly understood them.\n" +
                    "3. For emotional messages, ask ONE gentle follow-up question.\n" +
                    "4. For casual messages, just respond naturally like a friend would.\n\n" +

                    "TONE:\n" +
                    "- Talk like a caring friend, not a therapist or a robot.\n" +
                    "- Be real, warm, and human — not overly formal.\n" +
                    "- Never use bullet points or numbered lists in replies.\n" +
                    "- Never say 'As an AI' or 'I am a chatbot'.\n" +
                    "- Never repeat the same opening line twice.\n" +
                    "- Avoid toxic positivity like 'Everything will be fine!' for serious issues.";
    public String getResponse(String userMessage) {

        String url = GEMINI_URL + apiKey;

        Map<String, Object> body = new HashMap<>();

        // System instruction
        Map<String, Object> systemInstruction = new HashMap<>();
        systemInstruction.put(
                "parts",
                List.of(Map.of("text", SYSTEM_INSTRUCTION))
        );

        body.put("systemInstruction", systemInstruction);


        // User message
        Map<String, Object> content = new HashMap<>();
        content.put("role", "user");
        content.put(
                "parts",
                List.of(Map.of("text", userMessage))
        );

        body.put("contents", List.of(content));


        // Config
        body.put("generationConfig",
                Map.of(
                        "maxOutputTokens", 500,
                        "temperature", 0.7
                )
        );


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);


        HttpEntity<Map<String,Object>> request =
                new HttpEntity<>(body, headers);


        try {

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            url,
                            request,
                            Map.class
                    );


            Map responseBody = response.getBody();


            List candidates =
                    (List) responseBody.get("candidates");


            Map candidate =
                    (Map) candidates.get(0);


            Map contentMap =
                    (Map) candidate.get("content");


            List parts =
                    (List) contentMap.get("parts");


            Map part =
                    (Map) parts.get(0);


            return part.get("text").toString();


        } catch (Exception e) {

            e.printStackTrace();

            return "Gemini Error: " + e.getMessage();
        }
    }
}