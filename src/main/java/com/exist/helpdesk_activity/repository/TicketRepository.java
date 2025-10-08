package com.exist.helpdesk_activity.repository;

import com.exist.helpdesk_activity.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {
    List<Ticket> findByCreatedBy_EmployeeId(Long employeeId);
    List<Ticket> findByAssignedTo_EmployeeId(Long employeeId);
}
