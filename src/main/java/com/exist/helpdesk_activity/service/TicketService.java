package com.exist.helpdesk_activity.service;

import com.exist.helpdesk_activity.dto.TicketDTO;

import java.util.List;

public interface TicketService {
    List<TicketDTO> getAllTickets();
    TicketDTO getTicketById(Long id);
    List<TicketDTO> getTicketsByCreatedBy(Long employeeId);
    List<TicketDTO> getTicketsByAssignedTo(Long employeeId);
    List<TicketDTO> searchTickets(String status, Long createdById, Long assignedToId, String title);
    TicketDTO createTicket(TicketDTO dto, Long currentUserId);
    TicketDTO updateTicket(Long id, TicketDTO dto, Long currentUserId);
    TicketDTO assignTicket(Long ticketId, Long employeeId, Long currentUserId);
    void deleteTicket(Long id);
}
