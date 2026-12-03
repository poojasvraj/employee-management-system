package com.training.employeemanagement.service;

import com.training.employeemanagement.dto.EmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.exception.DuplicateEmailException;
import com.training.employeemanagement.exception.ResourceNotFoundException;
import com.training.employeemanagement.model.Employee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    // Temporary storage: data is cleared when the application stops.
    private final List <Employee>employees = new ArrayList<>();
    private int nextId = 1;

    public EmployeeResponse addEmployee(EmployeeRequest request) {
        String email = normalizeEmail(request.getEmail());

        boolean emailExists = employees.stream()
                .anyMatch(employee -> employee.getEmail().equalsIgnoreCase(email));

        if (emailExists) {
            throw new DuplicateEmailException(
                    "An employee with this email already exists");
        }

        Employee employee = new Employee(
                nextId++,
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                request.getDepartment().trim(),
                request.getDesignation().trim(),
                request.getSalary(),
                request.getMobileNumber()
        );

        employees.add(employee);
        return toResponse(employee);
    }

    public List <EmployeeResponse>getAllEmployees() {
        return employees.stream().map(this::toResponse).toList();
    }

    public EmployeeResponse getEmployeeById(Integer id) {
        return toResponse(findEmployee(id));
    }

    public EmployeeResponse updateEmployee(Integer id, EmployeeRequest request) {
        Employee employee = findEmployee(id);
        String email = normalizeEmail(request.getEmail());

        boolean emailUsedByAnother = employees.stream()
                .anyMatch(existing -> existing.getEmail().equalsIgnoreCase(email)
                        && !existing.getId().equals(id));

        if (emailUsedByAnother) {
            throw new DuplicateEmailException(
                    "That email is already used by another employee");
        }

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(email);
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setSalary(request.getSalary());
        employee.setMobileNumber(request.getMobileNumber());

        return toResponse(employee);
    }

    public void deleteEmployee(Integer id) {
        Employee employee = findEmployee(id);
        employees.remove(employee);
    }

    private Employee findEmployee(Integer id) {
        return employees.stream()
                .filter(employee -> employee.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary(),
                employee.getMobileNumber()
        );
    }
}