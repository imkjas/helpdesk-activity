package com.exist.helpdesk_activity.security;


import com.exist.helpdesk_activity.model.Employee;
import com.exist.helpdesk_activity.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;

public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        if (employee.getRole() == null) {
            throw new UsernameNotFoundException("User has no role assigned: " + username);
        }

        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + employee.getRole().getRoleName());

        return new User(
                employee.getUsername(),
                employee.getPassword(),
                Collections.singletonList(authority)
        );
    }
}
