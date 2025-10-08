package com.exist.helpdesk_activity.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {
    private Long employeeId;
    @NotBlank(message = "Username is require", groups = OnCreate.class)
    private String username;
    @NotBlank(message = "Password is required", groups = OnCreate.class)
    @Size(min = 6, message = "Password must be at least 6 characters", groups = OnCreate.class)
    private String password;

    @NotBlank(message = "Email is required", groups = OnCreate.class)
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "User type is required", groups = OnCreate.class)
    private String userType;

    @NotBlank(message = "First name is required", groups = OnCreate.class)
    private String firstName;

    @NotBlank(message = "Last name is required", groups = OnCreate.class)
    private String lastName;

    @Min(value = 18, message = "Age must be at least 18")
    private Integer age;

    private String address;

    @NotBlank(message = "Contact number is required", groups = OnCreate.class)
    private String contactNumber;

    @NotBlank(message = "Employment status is required", groups = OnCreate.class)
    private String employmentStatus;

    private Long roleId;
    private String roleName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public interface OnCreate {}
    public interface OnUpdate {}
}
