package com.exist.helpdesk_activity.service;

import com.exist.helpdesk_activity.dto.RoleDTO;

import java.util.List;

public interface RoleService {
    List<RoleDTO> getAllRoles();
    RoleDTO getRoleById(Long id);
    RoleDTO createRole(RoleDTO dto);
    RoleDTO updateRole(Long id, RoleDTO dto);
    void deleteRole(Long id);
}
