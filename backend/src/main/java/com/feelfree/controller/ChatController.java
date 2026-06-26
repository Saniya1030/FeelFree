package com.feelfree.controller;

import com.feelfree.model.Message;
import com.feelfree.repository.MessageRepository;
import com.feelfree.service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow frontend to call this API
public class ChatController {

    @Autowired
    private GeminiService geminiService;

    @Autowired
    private MessageRepository messageRepository;

    /**
     * POST /api/chat
     * Body: { "message": "I feel anxious", "userId": 1 }
     * Returns: { "reply": "That sounds really hard..." }
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, Object> body) {
        String userMessage = (String) body.get("message");
        Long userId = body.get("userId") != null
            ? Long.valueOf(body.get("userId").toString())
            : 0L; // 0 = anonymous/guest

        if (userMessage == null || userMessage.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        }

        // Save user message to DB
        messageRepository.save(new Message(userId, "USER", userMessage));

        // Get AI reply from Gemini
        String botReply = geminiService.getResponse(userMessage);

        // Save bot reply to DB
        messageRepository.save(new Message(userId, "BOT", botReply));

        return ResponseEntity.ok(Map.of("reply", botReply));
    }

    /**
     * GET /api/history?userId=1
     * Returns all messages for a user
     */
    @GetMapping("/history")
    public ResponseEntity<List<Message>> getHistory(@RequestParam(defaultValue = "0") Long userId) {
        List<Message> history = messageRepository.findByUserIdOrderBySentAtAsc(userId);
        return ResponseEntity.ok(history);
    }
}
