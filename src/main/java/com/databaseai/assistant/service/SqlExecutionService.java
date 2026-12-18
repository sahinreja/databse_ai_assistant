package com.databaseai.assistant.service;

import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SqlExecutionService {

    private static final int MAX_ROWS = 100;
    private static final int QUERY_TIMEOUT_SECONDS = 5;

    private final JdbcTemplate jdbcTemplate;

    public SqlExecutionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> executeQuery(String sql) {
        return jdbcTemplate.execute(
                (ConnectionCallback<? extends List<Map<String, Object>>>) connection -> {
                    try (Statement statement = connection.createStatement()) {
                        statement.setMaxRows(MAX_ROWS);
                        statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                        try (ResultSet resultSet = statement.executeQuery(sql)) {
                            List<Map<String, Object>> results = new ArrayList<>();
                            ResultSetMetaData metaData = resultSet.getMetaData();
                            int columnCount = metaData.getColumnCount();
                            while (resultSet.next()) {
                                Map<String, Object> row = new LinkedHashMap<>();
                                for (int i = 1; i <= columnCount; i++) {
                                    String columnName = metaData.getColumnLabel(i);
                                    Object value = resultSet.getObject(i);
                                    row.put(columnName, value);
                                }
                                results.add(row);
                            }
                            return results;
                        }
                    }
                }
        );
    }
}
