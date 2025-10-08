package com.exist.helpdesk_activity.service.impl;

import com.exist.helpdesk_activity.exception.ResourceNotFoundException;
import com.exist.helpdesk_activity.service.RemarkService;
import com.exist.helpdesk_activity.dto.RemarkDTO;
import com.exist.helpdesk_activity.model.Employee;
import com.exist.helpdesk_activity.model.Remark;
import com.exist.helpdesk_activity.model.Ticket;
import com.exist.helpdesk_activity.repository.EmployeeRepository;
import com.exist.helpdesk_activity.repository.RemarkRepository;
import com.exist.helpdesk_activity.repository.TicketRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RemarkServiceImpl implements RemarkService {

    // Setter injection - Allows optional dependencies or reconfiguration
    private RemarkRepository remarkRepository;
    private TicketRepository ticketRepository;
    private EmployeeRepository employeeRepository;

    @Autowired
    public void setRemarkRepository(RemarkRepository remarkRepository) {
        this.remarkRepository = remarkRepository;
    }

    @Autowired
    public void setTicketRepository(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Autowired
    public void setEmployeeRepository(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RemarkDTO> getRemarksByTicket(Long ticketId) {
        return remarkRepository.findByTicket_TicketId(ticketId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RemarkDTO addRemark(Long ticketId, RemarkDTO dto, Long currentUserId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        Employee creator = employeeRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Remark remark = new Remark();
        remark.setTicket(ticket);
        remark.setRemarkText(dto.getRemarkText());
        remark.setCreatedBy(creator);

        Remark saved = remarkRepository.save(remark);
        return convertToDTO(saved);
    }

    @Override
    public void deleteRemark(Long id) {
        if (!remarkRepository.existsById(id)) {
            throw new ResourceNotFoundException("Remark not found with id: " + id);
        }
        remarkRepository.deleteById(id);
    }

    @Override
    public RemarkDTO updateRemark(Long remarkId, RemarkDTO dto) {
        Remark remark = remarkRepository.findById(remarkId)
                .orElseThrow(() -> new ResourceNotFoundException("Remark not found with id: " + remarkId ));
        if (dto.getRemarkText() != null) {
            remark.setRemarkText(dto.getRemarkText());
        }

        Remark updated = remarkRepository.save(remark);
        return convertToDTO(updated);
    }

    private RemarkDTO convertToDTO(Remark remark) {
        RemarkDTO dto = new RemarkDTO();
        dto.setRemarkId(remark.getRemarkId());
        dto.setTicketId(remark.getTicket().getTicketId());
        dto.setRemarkText(remark.getRemarkText());
        dto.setCreatedById(remark.getCreatedBy().getEmployeeId());
        dto.setCreatedByName(remark.getCreatedBy().getFirstName() + " " +
                remark.getCreatedBy().getLastName());
        dto.setCreatedAt(remark.getCreatedAt());
        dto.setUpdatedAt(remark.getUpdatedAt());
        return dto;
    }
}