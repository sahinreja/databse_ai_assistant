package com.databaseai.assistant.service;

import com.databaseai.assistant.exception.AiServiceException;
import com.databaseai.assistant.validation.SqlValidator;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final ChatClient chatClient;
    private final SqlValidator sqlValidator;

    public ChatService(ChatClient chatClient, SqlValidator sqlValidator) {
        this.chatClient = chatClient;
        this.sqlValidator = sqlValidator;
    }

    private static final String SYSTEM_PROMPT = """
            You are an expert PostgreSQL database assistant.
            
            Your responsibility is to covert natural language question into PostgreSQL SQL queries.
            
            DATABASE SCHEMA:
            
            Table: employees
            
             - id: BIGINT, primary key
             - name: VARCHAR(100)
             - department: VARCHAR(100)
             - designation: VARCHAR(100)
             - salary: NUMERIC(12, 2)
             - age: INT
             - joining_date: DATE
             - created_at: TIMESTAMP
            
            RULES:
            
            1. Generate only PostgreSQL SELECT queries.
            2. Use only the employees table.
            3. Use only the column listed in the schema.
            4. Never generate INSERT, UPDATE, DELETE, DROP, ALTER or TRUNCATE statements.
            5. Use appropriate aggregate functions when needed.
            7. Return only the SQL query.
            8. Do not include the markdown code blocks or any line break quote.
            9. If the question can not be answered using this schema, record with: UNSUPPORTED_QUESTION
            """;

    public String generateAndValidateSql(String question) {
        String generatedSql;

        try {
            generatedSql = chatClient
                    .prompt() // build the prompt
                    .system(SYSTEM_PROMPT)
                    .user(question) // user question
                    .call()// execute the api call to the model
                    .content(); // extract the content
        } catch (Exception ex) {
            throw new AiServiceException("Unable to generate SQL using the AI service",
                    new IllegalStateException("Empty AI response"));
        }

        if (generatedSql == null || generatedSql.isBlank())
            throw new AiServiceException("AI returned an empty SQL response", null);

        // if it is unsupported question
        if (generatedSql.trim()
                .equalsIgnoreCase("UNSUPPORTED_QUESTION")) {
            throw new IllegalArgumentException(
                    "This question cannot be answered using the available database schema."
            );
        }

        // validate the sql
        sqlValidator.validate(generatedSql);

        return generatedSql;
    }
}
