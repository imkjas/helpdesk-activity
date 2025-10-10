package com.exist.helpdesk_activity.service.impl;

import com.exist.helpdesk_activity.exception.DuplicateResourceException;
import com.exist.helpdesk_activity.exception.ResourceNotFoundException;
import com.exist.helpdesk_activity.service.EmployeeService;
import com.exist.helpdesk_activity.dto.EmployeeDTO;
import com.exist.helpdesk_activity.model.Employee;
import com.exist.helpdesk_activity.model.Role;
import com.exist.helpdesk_activity.repository.EmployeeRepository;
import com.exist.helpdesk_activity.repository.RoleRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection - Best practice (immutable dependencies)
    public EmployeeServiceImpl (EmployeeRepository employeeRepository,
                                RoleRepository roleRepository,
                                PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or authentication.name == @employeeRepository.findById(#id).orElse(null)?.username")
    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return convertToDTO(employee);
    }

    //View Own Profile Method
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE)")
    public EmployeeDTO getOwnProfile() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() ->new ResourceNotFoundException("Employee not found"));
        return convertToDTO(employee);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        if (employeeRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        Employee employee = convertToEntity(dto);
        employee.setPassword(passwordEncoder.encode(dto.getPassword()));
        Employee saved = employeeRepository.save(employee);
        return convertToDTO(saved);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        if (dto.getEmail() != null && !dto.getEmail().equals(employee.getEmail())) {
            if (employeeRepository.existsByEmail(dto.getEmail())) {
                throw new DuplicateResourceException("Email already exists");
            }
            employee.setEmail(dto.getEmail());
        }

        if (dto.getFirstName() != null) employee.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) employee.setLastName(dto.getLastName());
        if (dto.getAge() != null) employee.setAge(dto.getAge());
        if (dto.getAddress() != null) employee.setAddress(dto.getAddress());
        if (dto.getContactNumber() != null) employee.setContactNumber(dto.getContactNumber());
        if (dto.getEmploymentStatus() != null) {
            employee.setEmploymentStatus(Employee.EmploymentStatus.valueOf(dto.getEmploymentStatus()));
        }
        if (dto.getRoleId() != null) {
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
            employee.setRole(role);
        }

        Employee updated = employeeRepository.save(employee);
        return convertToDTO(updated);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDTO assignRole(Long employeeId, Long roleId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        employee.setRole(role);
        Employee updated = employeeRepository.save(employee);
        return convertToDTO(updated);
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setUsername(employee.getUsername());
        dto.setEmail(employee.getEmail());
        //dto.setUserType(employee.getUserType().name());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setAge(employee.getAge());
        dto.setAddress(employee.getAddress());
        dto.setContactNumber(employee.getContactNumber());
        dto.setEmploymentStatus(employee.getEmploymentStatus().name());
        if (employee.getRole() != null) {
            dto.setRoleId(employee.getRole().getRoleId());
            dto.setRoleName(employee.getRole().getRoleName());
        }
        dto.setCreatedAt(employee.getCreatedAt());
        dto.setUpdatedAt(employee.getUpdatedAt());
        return dto;
    }

    private Employee convertToEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        dto.setEmployeeId(employee.getEmployeeId());
        employee.setUsername(dto.getUsername());
        employee.setPassword(dto.getPassword());
        employee.setEmail(dto.getEmail());
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setAge(dto.getAge());
        employee.setAddress(dto.getAddress());
        employee.setContactNumber(dto.getContactNumber());
        employee.setEmploymentStatus(Employee.EmploymentStatus.valueOf(dto.getEmploymentStatus()));

        if (dto.getRoleId() != null) {
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
            employee.setRole(role);
        }

        return employee;
    }
}