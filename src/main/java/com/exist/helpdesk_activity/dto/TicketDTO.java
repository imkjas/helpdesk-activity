package com.exist.helpdesk_activity.dto;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {
    private Long ticketId;
    private String ticketNumber;

    @NotBlank(message = "Title is required", groups = OnCreate.class)
    private String title;

    @NotBlank(message = "Body is required", groups = OnCreate.class)
    private String body;

    private Long createdById;
    private String createdByName;
    private Long assignedToId;
    private String assignedToName;
    private String status;
    private Long updatedById;
    private String updatedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RemarkDTO> remarks;

    public interface OnCreate {}
    public interface OnUpdate {}
}
