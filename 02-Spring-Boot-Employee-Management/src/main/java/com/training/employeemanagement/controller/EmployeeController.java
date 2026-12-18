package com.training.employeemanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.employeemanagement.dto.EmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
        private final EmployeeService service;
        public EmployeeController(EmployeeService service) { this.service = service; }
        @PostMapping
        public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createEmployee(request));
}
@GetMapping
        public ResponseEntity<List<EmployeeResponse>> getAll() { return ResponseEntity.ok(service.getAllEmployees()); }
        @GetMapping("/{id}")
        public ResponseEntity<EmployeeResponse> getById(@PathVariable String id) { return ResponseEntity.ok(service.getEmployeeById(id)); }
        @PutMapping("/{id}")
        public ResponseEntity<EmployeeResponse> update(@PathVariable String id, @Valid @RequestBody EmployeeRequest request) {
                return ResponseEntity.ok(service.updateEmployee(id, request));
        }
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable String id) { service.deleteEmployee(id); return ResponseEntity.noContent().build(); }
        @GetMapping("/department/{department}")
        public ResponseEntity<List<EmployeeResponse>> byDepartment(@PathVariable String department) { return ResponseEntity.ok(service.getByDepartment(department)); }
        @GetMapping("/type/{type}")
        public ResponseEntity<List<EmployeeResponse>> byType(@PathVariable String type) { return ResponseEntity.ok(service.getByType(type)); }
}