package com.databaseai.assistant.repository;

import com.databaseai.assistant.dto.EmployeeResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class EmployeeRepository {

    private final JdbcTemplate jdbcTemplate;

    public EmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<EmployeeResponse> findAll() {
        String sql = """
                select id, name, department, designation, salary, age, joining_date
                from employees order by id desc
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new EmployeeResponse(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getString("designation"),
                        rs.getBigDecimal("salary"),
                        rs.getObject("age", Integer.class),
                        rs.getObject("joining_date", LocalDate.class)
                )
        );
    }
}
