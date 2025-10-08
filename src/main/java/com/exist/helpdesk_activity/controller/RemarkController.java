package com.exist.helpdesk_activity.controller;

import com.exist.helpdesk_activity.dto.RemarkDTO;
import com.exist.helpdesk_activity.service.RemarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/remarks")
public class RemarkController {

    @Autowired
    private RemarkService remarkService;

    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<RemarkDTO>> getRemarksByTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(remarkService.getRemarksByTicket(ticketId));
    }

    @PostMapping("/ticket/{ticketId}")
    public ResponseEntity<RemarkDTO> addRemark(
            @PathVariable Long ticketId,
            @Validated(RemarkDTO.OnCreate.class) @RequestBody RemarkDTO dto,
            @RequestParam Long currentUserId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(remarkService.addRemark(ticketId, dto, currentUserId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RemarkDTO> updateRemark(
            @PathVariable Long id,
            @Validated(RemarkDTO.OnUpdate.class) @RequestBody RemarkDTO dto) {
        return ResponseEntity.ok(remarkService.updateRemark(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRemark(@PathVariable Long id) {
        remarkService.deleteRemark(id);
        return ResponseEntity.noContent().build();
    }
}
