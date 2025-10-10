package com.exist.helpdesk_activity.repository;

import com.exist.helpdesk_activity.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUsername(String username);
    List<Employee> findByRole_RoleName(String roleName);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
