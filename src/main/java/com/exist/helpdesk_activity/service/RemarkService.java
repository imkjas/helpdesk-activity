package com.exist.helpdesk_activity.service;

import com.exist.helpdesk_activity.dto.RemarkDTO;
import com.exist.helpdesk_activity.repository.EmployeeRepository;
import com.exist.helpdesk_activity.repository.RemarkRepository;
import com.exist.helpdesk_activity.repository.TicketRepository;

import java.util.List;

public interface RemarkService {

    void setRemarkRepository(RemarkRepository remarkRepository);
    void setTicketRepository(TicketRepository ticketRepository);
    void setEmployeeRepository(EmployeeRepository employeeRepository);
    List<RemarkDTO> getRemarksByTicket(Long ticketId);
    RemarkDTO addRemark(Long ticketId, RemarkDTO dto, Long currentUserId);
    void deleteRemark(Long id);
}
