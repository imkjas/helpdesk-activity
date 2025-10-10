package com.exist.helpdesk_activity.service;

import com.exist.helpdesk_activity.dto.EmployeeDTO;

import java.util.List;

public interface EmployeeService {
    List<EmployeeDTO> getAllEmployees();
    EmployeeDTO getEmployeeById(Long id);
    EmployeeDTO createEmployee(EmployeeDTO dto);
    EmployeeDTO updateEmployee(Long id, EmployeeDTO dto);
    void deleteEmployee(Long id);
    EmployeeDTO assignRole(Long employeeId, Long roleId);
    EmployeeDTO getOwnProfile();
}
