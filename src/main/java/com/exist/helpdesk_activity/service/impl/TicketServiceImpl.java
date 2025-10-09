package com.exist.helpdesk_activity.service.impl;

import com.exist.helpdesk_activity.exception.ResourceNotFoundException;
import com.exist.helpdesk_activity.service.TicketService;
import com.exist.helpdesk_activity.dto.RemarkDTO;
import com.exist.helpdesk_activity.dto.TicketDTO;
import com.exist.helpdesk_activity.model.Employee;
import com.exist.helpdesk_activity.model.Ticket;
import com.exist.helpdesk_activity.repository.EmployeeRepository;
import com.exist.helpdesk_activity.repository.TicketRepository;
import com.exist.helpdesk_activity.specification.TicketSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TicketServiceImpl implements TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TicketDTO> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TicketDTO getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        return convertToDTO(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketDTO> getTicketsByCreatedBy(Long employeeId) {
        return ticketRepository.findByCreatedBy_EmployeeId(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketDTO> getTicketsByAssignedTo(Long employeeId) {
        return ticketRepository.findByAssignedTo_EmployeeId(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketDTO> searchTickets(String status, Long createdById, Long assignedToId, String title, int page, int size) {
        Specification<Ticket> spec = TicketSpecification.filterTickets(status, createdById, assignedToId, title);
        Pageable pageable = PageRequest.of(page, size);
        return ticketRepository.findAll(spec, pageable)
                .map(this::convertToDTO);
    }

    @Override
    public TicketDTO createTicket(TicketDTO dto, Long currentUserId) {
        Employee creator = employeeRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Ticket ticket = new Ticket();
        ticket.setTitle(dto.getTitle());
        ticket.setBody(dto.getBody());
        ticket.setCreatedBy(creator);

        // Assign to specified employee or default to first admin
        if (dto.getAssignedToId() != null) {
            Employee assignee = employeeRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            ticket.setAssignedTo(assignee);
        } else {
            // Default: assign to first admin found
            Employee admin = employeeRepository.findAll().stream()
                    //.filter(e -> e.getUserType() == Employee.UserType.ADMIN)
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("No admin found"));
            ticket.setAssignedTo(admin);
        }

        ticket.setStatus(dto.getStatus() != null ?
                Ticket.TicketStatus.valueOf(dto.getStatus()) : Ticket.TicketStatus.DRAFT);
        ticket.setUpdatedBy(creator);

        Ticket saved = ticketRepository.save(ticket);
        return convertToDTO(saved);
    }

    @Override
    public TicketDTO updateTicket(Long id, TicketDTO dto, Long currentUserId) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        Employee updater = employeeRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (dto.getTitle() != null) ticket.setTitle(dto.getTitle());
        if (dto.getBody() != null) ticket.setBody(dto.getBody());
        if (dto.getStatus() != null) {
            ticket.setStatus(Ticket.TicketStatus.valueOf(dto.getStatus()));
        }
        if (dto.getAssignedToId() != null) {
            Employee assignee = employeeRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            ticket.setAssignedTo(assignee);
        }

        ticket.setUpdatedBy(updater);

        Ticket updated = ticketRepository.save(ticket);
        return convertToDTO(updated);
    }

    @Override
    public TicketDTO assignTicket(Long ticketId, Long employeeId, Long currentUserId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        Employee assignee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        Employee updater = employeeRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        ticket.setAssignedTo(assignee);
        ticket.setUpdatedBy(updater);

        Ticket updated = ticketRepository.save(ticket);
        return convertToDTO(updated);
    }

    @Override
    public void deleteTicket(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + id);
        }
        ticketRepository.deleteById(id);
    }
    private TicketDTO convertToDTO(Ticket ticket) {
        TicketDTO dto = new TicketDTO();
        dto.setTicketId(ticket.getTicketId());
        dto.setTicketNumber(ticket.getTicketNumber());
        dto.setTitle(ticket.getTitle());
        dto.setBody(ticket.getBody());
        dto.setCreatedById(ticket.getCreatedBy().getEmployeeId());
        dto.setCreatedByName(ticket.getCreatedBy().getFirstName() + " " + ticket.getCreatedBy().getLastName());
        dto.setAssignedToId(ticket.getAssignedTo().getEmployeeId());
        dto.setAssignedToName(ticket.getAssignedTo().getFirstName() + " " + ticket.getAssignedTo().getLastName());
        dto.setStatus(ticket.getStatus().name());
        if (ticket.getUpdatedBy() != null) {
            dto.setUpdatedById(ticket.getUpdatedBy().getEmployeeId());
            dto.setUpdatedByName(ticket.getUpdatedBy().getFirstName() + " " + ticket.getUpdatedBy().getLastName());
        }
        dto.setCreatedAt(ticket.getCreatedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());

        if (ticket.getRemarks() != null && !ticket.getRemarks().isEmpty()) {
            List<RemarkDTO> remarkDTOs = ticket.getRemarks().stream()
                    .map(remark -> {
                        RemarkDTO remarkDTO = new RemarkDTO();
                        remarkDTO.setRemarkId(remark.getRemarkId());
                        remarkDTO.setTicketId(remark.getTicket().getTicketId());
                        remarkDTO.setRemarkText(remark.getRemarkText());
                        remarkDTO.setCreatedById(remark.getCreatedBy().getEmployeeId());
                        remarkDTO.setCreatedByName(remark.getCreatedBy().getFirstName() + " " +
                                remark.getCreatedBy().getLastName());
                        remarkDTO.setCreatedAt(remark.getCreatedAt());
                        remarkDTO.setUpdatedAt(remark.getUpdatedAt());
                        return remarkDTO;
                    })
                    .collect(Collectors.toList());
            dto.setRemarks(remarkDTOs);
        }

        return dto;
    }
}