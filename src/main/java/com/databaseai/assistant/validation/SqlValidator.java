package com.databaseai.assistant.validation;

import com.databaseai.assistant.security.TableAccessPolicy;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.util.TablesNamesFinder;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class SqlValidator {

    private final TableAccessPolicy tableAccessPolicy;

    public SqlValidator(
            TableAccessPolicy tableAccessPolicy
    ) {

        this.tableAccessPolicy = tableAccessPolicy;
    }

    public void validate(String sql) {

        if (sql == null || sql.isBlank()) {

            throw new IllegalArgumentException(
                    "SQL query cannot be empty"
            );
        }

        try {

            Statements statements =
                    CCJSqlParserUtil.parseStatements(sql);

            if (statements.size() != 1) {

                throw new IllegalArgumentException(
                        "Only one SQL statement is allowed"
                );
            }

            Statement statement = statements.get(0);

            if (!(statement instanceof Select)) {

                throw new IllegalArgumentException(
                        "Only SELECT queries are allowed"
                );
            }

            Set<String> tables =
                    new TablesNamesFinder()
                            .getTables(statement);

            if (tables.isEmpty()) {

                throw new IllegalArgumentException(
                        "Query must reference an authorized table"
                );
            }

            for (String table : tables) {

                validateTable(table);
            }

        } catch (JSQLParserException ex) {

            throw new IllegalArgumentException(
                    "Invalid SQL query",
                    ex
            );
        }
    }

    private void validateTable(String table) {

        if (!tableAccessPolicy
                .getAllowedTables()
                .contains(table)) {

            throw new IllegalArgumentException(
                    "Unauthorized table: " + table
            );
        }
    }
}