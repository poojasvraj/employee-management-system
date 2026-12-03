package com.training.employeemanagement.dto;

public record EmployeeResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String department,
        String designation,
        double salary,
        String mobileNumber
) {
}