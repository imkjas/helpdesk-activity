package com.exist.helpdesk_activity.service.impl;

import com.exist.helpdesk_activity.exception.ResourceNotFoundException;
import com.exist.helpdesk_activity.exception.ForbiddenException;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TicketServiceImpl implements TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee getCurrentEmployee() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return employeeRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public List<TicketDTO> getAllTickets() {
        Employee currentEmployee = getCurrentEmployee();

        if (currentEmployee.getRole().getRoleName().equals("ADMIN")) {
            return ticketRepository.findAll().stream()
                    .filter(t -> t.getStatus() == Ticket.TicketStatus.FILED ||
                            t.getStatus() == Ticket.TicketStatus.INPROGRESS ||
                            t.getStatus() == Ticket.TicketStatus.CLOSED)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } else {
            return ticketRepository.findAll().stream()
                    .filter(t -> t.getCreatedBy().getEmployeeId().equals(currentEmployee.getEmployeeId()) ||
                                        t.getAssignedTo().getEmployeeId().equals(currentEmployee.getEmployeeId()))
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public TicketDTO getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        Employee currentEmployee = getCurrentEmployee();
        if (!canAccessTicket(ticket, currentEmployee)) {
            throw new ForbiddenException("You cannot access this ticket");
        }
        return convertToDTO(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public List<TicketDTO> getTicketsByCreatedBy(Long employeeId) {
        return ticketRepository.findByCreatedBy_EmployeeId(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public List<TicketDTO> getTicketsByAssignedTo(Long employeeId) {
        return ticketRepository.findByAssignedTo_EmployeeId(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<TicketDTO> searchTickets(String status, Long createdById, Long assignedToId, String title, int page, int size) {
        Specification<Ticket> spec = TicketSpecification.filterTickets(status, createdById, assignedToId, title);
        Pageable pageable = PageRequest.of(page, size);
        return ticketRepository.findAll(spec, pageable)
                .map(this::convertToDTO);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public TicketDTO createTicket(TicketDTO dto) {
        Employee creator = getCurrentEmployee();

        Ticket ticket = new Ticket();
        ticket.setTitle(dto.getTitle());
        ticket.setBody(dto.getBody());
        ticket.setCreatedBy(creator);

        if (dto.getAssignedToId() != null) {
            Employee assignee = employeeRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            ticket.setAssignedTo(assignee);
        } else {
            // First admin
            Employee admin = employeeRepository.findByRole_RoleName("ADMIN").stream()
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
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public TicketDTO updateTicket(Long id, TicketDTO dto) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        Employee updater = getCurrentEmployee();

        if (!canModifyTicket(ticket, updater)) {
            throw new ForbiddenException("You cannot modify this ticket");
        }

        if (dto.getTitle() != null) ticket.setTitle(dto.getTitle());
        if (dto.getBody() != null) ticket.setBody(dto.getBody());
        if (dto.getStatus() != null) {
            ticket.setStatus(Ticket.TicketStatus.valueOf(dto.getStatus()));
        }

        if (dto.getAssignedToId() != null && updater.getRole().getRoleName().equals("ADMIN")) {
            Employee assignee = employeeRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            ticket.setAssignedTo(assignee);
        }

        ticket.setUpdatedBy(updater);

        Ticket updated = ticketRepository.save(ticket);
        return convertToDTO(updated);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public TicketDTO assignTicket(Long ticketId, Long employeeId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        Employee assignee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        Employee updater = getCurrentEmployee();

        ticket.setAssignedTo(assignee);
        ticket.setUpdatedBy(updater);

        Ticket updated = ticketRepository.save(ticket);
        return convertToDTO(updated);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteTicket(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + id);
        }
        ticketRepository.deleteById(id);
    }

    private boolean canAccessTicket(Ticket ticket, Employee employee) {
        if (employee.getRole().getRoleName().equals("ADMIN")) {
            return true;
        }
        return ticket.getCreatedBy().getEmployeeId().equals(employee.getEmployeeId()) ||
                ticket.getAssignedTo().getEmployeeId().equals(employee.getEmployeeId());
    }

    private boolean canModifyTicket(Ticket ticket, Employee employee) {
        if (employee.getRole().getRoleName().equals("ADMIN")) {
            return true;
        }
        return ticket.getAssignedTo().getEmployeeId().equals(employee.getEmployeeId());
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