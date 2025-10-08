package com.exist.helpdesk_activity.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemarkDTO {
    private Long remarkId;
    private Long ticketId;

    @NotBlank(message = "Remark text is required", groups = OnCreate.class)
    private String remarkText;

    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Validation groups
    public interface OnCreate {}
    public interface OnUpdate {}
}
