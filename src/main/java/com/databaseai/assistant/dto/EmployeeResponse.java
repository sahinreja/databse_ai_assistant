package com.databaseai.assistant.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse (
        Long id,
        String name,
        String department,
        String designation,
        BigDecimal salary,
        Integer age,
        LocalDate joiningDate
){
}
