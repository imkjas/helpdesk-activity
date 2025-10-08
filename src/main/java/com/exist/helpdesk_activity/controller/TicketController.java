package com.exist.helpdesk_activity.controller;

import com.exist.helpdesk_activity.dto.TicketDTO;
import com.exist.helpdesk_activity.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<TicketDTO>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDTO> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @GetMapping("/created-by/{employeeId}")
    public ResponseEntity<List<TicketDTO>> getTicketsByCreatedBy(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ticketService.getTicketsByCreatedBy(employeeId));
    }

    @GetMapping("/assigned-to/{employeeId}")
    public ResponseEntity<List<TicketDTO>> getTicketsByAssignedTo(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ticketService.getTicketsByAssignedTo(employeeId));
    }

    @GetMapping("/search")
    public Page<TicketDTO> searchTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long createdById,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ticketService.searchTickets(status, createdById, assignedToId, title, page, size);
    }

    @PostMapping
    public ResponseEntity<TicketDTO> createTicket(
            @Validated(TicketDTO.OnCreate.class) @RequestBody TicketDTO dto,
            @RequestParam Long currentUserId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.createTicket(dto, currentUserId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketDTO> updateTicket(
            @PathVariable Long id,
            @Validated(TicketDTO.OnUpdate.class) @RequestBody TicketDTO dto,
            @RequestParam Long currentUserId) {
        return ResponseEntity.ok(ticketService.updateTicket(id, dto, currentUserId));
    }

    @PostMapping("/{ticketId}/assign/{employeeId}")
    public ResponseEntity<TicketDTO> assignTicket(
            @PathVariable Long ticketId,
            @PathVariable Long employeeId,
            @RequestParam Long currentUserId) {
        return ResponseEntity.ok(ticketService.assignTicket(ticketId, employeeId, currentUserId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }
}