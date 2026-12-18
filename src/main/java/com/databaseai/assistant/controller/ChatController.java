package com.databaseai.assistant.controller;

import com.databaseai.assistant.dto.ChatAnswer;
import com.databaseai.assistant.dto.ChatRequest;
import com.databaseai.assistant.service.ChatService;
import com.databaseai.assistant.service.SqlExecutionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class ChatController {
    private final ChatService chatService;
    private final SqlExecutionService sqlExecutionService;

    public ChatController(ChatService chatService, SqlExecutionService sqlExecutionService) {
        this.chatService = chatService;
        this.sqlExecutionService = sqlExecutionService;
    }

    @PostMapping("/chat")
    public ChatAnswer chat(@Valid @RequestBody ChatRequest chatRequest){
        String sql = chatService.generateAndValidateSql(chatRequest.question());
        List<Map<String,Object>> data = sqlExecutionService.executeQuery(sql);
        return new ChatAnswer(sql, data, data.size());
    }
}
