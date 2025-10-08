package com.exist.helpdesk_activity.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDTO {
    private Long roleId;

    @NotBlank(message = "Role name is required", groups = OnCreate.class)
    private String roleName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public interface OnCreate {}
    public interface OnUpdate {}
}
