
package com.databaseai.assistant.validation;

import java.util.List;
import java.util.Locale;

import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.util.TablesNamesFinder;

import org.springframework.stereotype.Component;

@Component
public class SqlValidator {

    private static final String ALLOWED_TABLE = "employees";

    public void validate(String sql) {

        System.out.println(sql);

        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException(
                    "Generated SQL cannot be empty"
            );
        }

        try {
            // Step 1: Parse all SQL statements
            var statements =
                    CCJSqlParserUtil.parseStatements(sql);

            // Step 2: Allow exactly one statement
            if (statements.getStatements().size() != 1) {
                throw new IllegalArgumentException(
                        "Only one SQL statement is allowed"
                );
            }

            Statement statement =
                    statements.getStatements().get(0);

            // Step 3: Allow only SELECT
            if (!(statement instanceof Select)) {
                throw new IllegalArgumentException(
                        "Only SELECT queries are allowed"
                );
            }

            // Step 4: Find all referenced tables
            List<String> tables =
                    new TablesNamesFinder().getTableList(statement);

            // Step 5: Check table allowlist
            if (tables.isEmpty()) {
                throw new IllegalArgumentException(
                        "Query must reference the employees table"
                );
            }

            for (String table : tables) {

                String normalizedTable =
                        table.toLowerCase(Locale.ROOT);

                if (!ALLOWED_TABLE.equals(normalizedTable)) {
                    throw new IllegalArgumentException(
                            "Access to table '" + table
                                    + "' is not allowed"
                    );
                }
            }

        } catch (IllegalArgumentException ex) {
            throw ex;

        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Invalid SQL query: " + ex.getMessage(),
                    ex
            );
        }
    }
}
