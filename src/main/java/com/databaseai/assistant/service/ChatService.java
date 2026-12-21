package com.databaseai.assistant.service;

import com.databaseai.assistant.exception.AiServiceException;
import com.databaseai.assistant.prompt.SqlPromptTemplate;
import com.databaseai.assistant.validation.SqlValidator;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ChatService {
    private final ChatClient chatClient;
    private final SchemaContextService schemaContextService;
    private final SqlValidator sqlValidator;

    public ChatService(ChatClient chatClient, SchemaContextService schemaContextService, SqlValidator sqlValidator) {
        this.chatClient = chatClient;
        this.schemaContextService = schemaContextService;
        this.sqlValidator = sqlValidator;
    }

    public String generateAndValidateSql(String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question can not be empty!"
            );
        }

        // Step 1: Retrieve the dynamic database schema
        String schemaContext = schemaContextService.generateSchemaContext();

        // Step 2: Create system prompt template
        SystemPromptTemplate promptTemplate = new SystemPromptTemplate(
                SqlPromptTemplate.SYSTEM_PROMPT
        );

        // Step 3: Bind the database schem to the template
        Message systemMessage = promptTemplate.createMessage(
                Map.of("schema", schemaContext)
        );

        // Step 4: Create user message
        UserMessage userMessage = new UserMessage(question);

        // Step 5: Combine message into a prompt
        Prompt prompt = new Prompt(
                List.of(systemMessage, userMessage)
        );

        // Step 6: Send prompt to OpenAI
        String generatedSql;

        try {
            generatedSql = chatClient
                    .prompt(prompt) // build the prompt
                    .call()// execute the api call to the model
                    .content(); // extract the content
        } catch (Exception ex) {
            throw new AiServiceException("Unable to generate SQL using the AI service", ex);
        }

        // Step 7: Validate AI response
        if (generatedSql == null || generatedSql.isBlank())
            throw new AiServiceException("AI returned an empty SQL response");

        generatedSql = generatedSql.strip();

        // Step 8: Handle unsupported questions
        if ("UNSUPPORTED_QUESTION"
                .equalsIgnoreCase(generatedSql)) {

            throw new IllegalArgumentException(
                    "Question cannot be answered using "
                            + "the available database schema"
            );
        }

        // Step 9: Validate generated SQL

        sqlValidator.validate(generatedSql);

        // Step 10: Return validated SQL

        return generatedSql;
    }
}
