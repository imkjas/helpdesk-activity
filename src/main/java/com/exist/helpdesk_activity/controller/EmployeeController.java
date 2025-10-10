package com.exist.helpdesk_activity.controller;

import com.exist.helpdesk_activity.dto.EmployeeDTO;
import com.exist.helpdesk_activity.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<EmployeeDTO> getOwnProfile() {
        return ResponseEntity.ok(employeeService.getOwnProfile());
    }

    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(
            @Validated(EmployeeDTO.OnCreate.class) @RequestBody EmployeeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.createEmployee(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @PathVariable Long id,
            @Validated(EmployeeDTO.OnUpdate.class) @RequestBody EmployeeDTO dto) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{employeeId}/assign-role/{roleId}")
    public ResponseEntity<EmployeeDTO> assignRole(
            @PathVariable Long employeeId,
            @PathVariable Long roleId) {
        return ResponseEntity.ok(employeeService.assignRole(employeeId, roleId));
    }
}